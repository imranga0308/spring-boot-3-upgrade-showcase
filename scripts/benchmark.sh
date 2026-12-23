#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

JAVA_HOME="${JAVA_HOME:-}"
JAVA_BIN="${JAVA_BIN:-${JAVA_HOME:+$JAVA_HOME/bin/}java}"
JAR="${JAR:-build/libs/hr-leave-service-1.0.0-SNAPSHOT.jar}"
OUT_DIR="${OUT_DIR:-benchmark-results}"
LABEL="${LABEL:-run}"
PORT="${PORT:-18080}"
WARM_REQUESTS="${WARM_REQUESTS:-50}"
LOAD_REQUESTS="${LOAD_REQUESTS:-200}"

mkdir -p "$OUT_DIR"

if [[ ! -f "$JAR" ]]; then
  echo "missing jar: $JAR" >&2
  exit 1
fi

echo "label=$LABEL java=$("$JAVA_BIN" -version 2>&1 | head -1)" | tee "$OUT_DIR/${LABEL}-env.txt"
uname -a | tee -a "$OUT_DIR/${LABEL}-env.txt"
grep -m1 'model name' /proc/cpuinfo | tee -a "$OUT_DIR/${LABEL}-env.txt"
grep MemTotal /proc/meminfo | tee -a "$OUT_DIR/${LABEL}-env.txt"

JVM_FLAGS=(-Xms256m -Xmx512m -XX:+UseG1GC)

startup_times=()
for i in 1 2 3; do
  log="$OUT_DIR/${LABEL}-startup-$i.log"
  start_epoch=$(date +%s.%N)
  "$JAVA_BIN" "${JVM_FLAGS[@]}" -jar "$JAR" \
    --server.port="$PORT" \
    --spring.main.lazy-initialization=false \
    >"$log" 2>&1 &
  pid=$!
  ready=0
  for _ in $(seq 1 120); do
    if curl -sf "http://127.0.0.1:${PORT}/actuator/health" >/dev/null; then
      ready=1
      break
    fi
    sleep 0.25
  done
  if [[ "$ready" -ne 1 ]]; then
    kill "$pid" 2>/dev/null || true
    echo "startup failed; see $log" >&2
    exit 1
  fi
  end_epoch=$(date +%s.%N)
  elapsed=$(awk -v s="$start_epoch" -v e="$end_epoch" 'BEGIN{printf "%.3f", e - s}')
  echo "$elapsed" >"$OUT_DIR/${LABEL}-startup-$i.time"
  startup_times+=("$elapsed")
  kill "$pid"
  wait "$pid" 2>/dev/null || true
  sleep 1
done

"$JAVA_BIN" "${JVM_FLAGS[@]}" -jar "$JAR" --server.port="$PORT" >"$OUT_DIR/${LABEL}-steady.log" 2>&1 &
steady_pid=$!
trap 'kill "$steady_pid" 2>/dev/null || true' EXIT

for _ in $(seq 1 120); do
  if curl -sf "http://127.0.0.1:${PORT}/actuator/health" >/dev/null; then
    break
  fi
  sleep 0.25
done

token=$(curl -sf -H 'Content-Type: application/json' \
  -d '{"username":"alice","password":"password"}' \
  "http://127.0.0.1:${PORT}/api/auth/login" | sed -n 's/.*"accessToken":"\([^"]*\)".*/\1/p')

rss_kb=$(ps -o rss= -p "$steady_pid" | tr -d ' ')
echo "rss_kb=$rss_kb" | tee "$OUT_DIR/${LABEL}-memory.txt"

for _ in $(seq 1 "$WARM_REQUESTS"); do
  curl -sf -H "Authorization: Bearer $token" "http://127.0.0.1:${PORT}/api/leave-requests?page=0&size=10" >/dev/null
done

lat_file="$OUT_DIR/${LABEL}-latencies.txt"
: >"$lat_file"
for _ in $(seq 1 "$LOAD_REQUESTS"); do
  ms=$(curl -sf -o /dev/null -w '%{time_total}' \
    -H "Authorization: Bearer $token" \
    "http://127.0.0.1:${PORT}/api/leave-requests?page=0&size=10")
  awk -v s="$ms" 'BEGIN{printf "%.3f\n", s*1000}' >>"$lat_file"
done

python3 - "$lat_file" "$OUT_DIR/${LABEL}-summary.txt" "${startup_times[@]}" <<'PY'
import statistics, sys
lat_path, summary_path = sys.argv[1], sys.argv[2]
startup = [float(x) for x in sys.argv[3:]]
with open(lat_path) as f:
    vals = sorted(float(line.strip()) for line in f if line.strip())
if not vals:
    raise SystemExit('no latency samples')

def pct(p):
    idx = int(round((p / 100) * (len(vals) - 1)))
    return vals[idx]

lines = [
    f"startup_sec_median={statistics.median(startup):.3f}",
    f"startup_runs_sec={','.join(f'{s:.3f}' for s in startup)}",
    f"latency_ms_p50={pct(50):.2f}",
    f"latency_ms_p95={pct(95):.2f}",
    f"latency_samples={len(vals)}",
]
open(summary_path, 'w').write('\n'.join(lines) + '\n')
print('\n'.join(lines))
PY

echo "wrote $OUT_DIR/${LABEL}-summary.txt"