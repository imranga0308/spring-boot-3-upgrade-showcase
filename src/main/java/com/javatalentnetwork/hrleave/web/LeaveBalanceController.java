package com.javatalentnetwork.hrleave.web;

import com.javatalentnetwork.hrleave.domain.LeaveBalance;
import com.javatalentnetwork.hrleave.domain.LeaveType;
import com.javatalentnetwork.hrleave.security.SecurityUtils;
import com.javatalentnetwork.hrleave.service.LeaveBalanceService;
import com.javatalentnetwork.hrleave.web.dto.BalanceBatchRequest;
import com.javatalentnetwork.hrleave.web.dto.LeaveBalanceResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/leave-balances")
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    public LeaveBalanceController(LeaveBalanceService leaveBalanceService) {
        this.leaveBalanceService = leaveBalanceService;
    }

    @GetMapping("/users/{userId}")
    public List<LeaveBalanceResponse> listForUser(@PathVariable Long userId,
                                                  @RequestParam(defaultValue = "2025") int year) {
        return leaveBalanceService.balancesForUser(userId, year).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @PostMapping("/batch")
    public List<LeaveBalanceResponse> batch(@Valid @RequestBody BalanceBatchRequest request) {
        List<LeaveBalanceService.BalanceRow> rows = request.rows().stream()
                .map(row -> new LeaveBalanceService.BalanceRow(row.userId(), row.leaveType(), row.days()))
                .collect(Collectors.toList());
        Long actorId = SecurityUtils.currentUser().getId();
        return leaveBalanceService.uploadBalances(rows, request.calendarYear(), actorId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @PostMapping("/batch/csv")
    public List<LeaveBalanceResponse> batchCsv(@RequestParam int calendarYear,
                                               @RequestParam("file") MultipartFile file) throws IOException {
        List<LeaveBalanceService.BalanceRow> rows = parseCsv(file);
        Long actorId = SecurityUtils.currentUser().getId();
        return leaveBalanceService.uploadBalances(rows, calendarYear, actorId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private List<LeaveBalanceService.BalanceRow> parseCsv(MultipartFile file) throws IOException {
        List<LeaveBalanceService.BalanceRow> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean headerSkipped = false;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                String[] parts = line.split(",");
                if (parts.length < 3) {
                    throw new IllegalArgumentException("CSV row must be userId,leaveType,days");
                }
                LeaveType parsedType = LeaveType.valueOf(parts[1].trim());
                rows.add(new LeaveBalanceService.BalanceRow(
                        Long.parseLong(parts[0].trim()),
                        parsedType,
                        new BigDecimal(parts[2].trim())));
            }
        }
        return rows;
    }

    private LeaveBalanceResponse toResponse(LeaveBalance balance) {
        return new LeaveBalanceResponse(
                balance.getUserId(),
                balance.getLeaveType(),
                balance.getCalendarYear(),
                balance.getDaysRemaining());
    }
}