package org.ikigaidigital.timedeposit.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ikigaidigital.timedeposit.application.port.in.GetAllTimeDepositsUseCase;
import org.ikigaidigital.timedeposit.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.model.Withdrawal;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

@RestController
@RequestMapping("/api/v1/time-deposits")
@Tag(name = "Time deposits", description = "Time deposit balance operations")
public class TimeDepositController {
    private final GetAllTimeDepositsUseCase getAllTimeDeposits;
    private final UpdateBalancesUseCase updateBalances;
    private final Clock clock;

    public TimeDepositController(GetAllTimeDepositsUseCase getAllTimeDeposits,
                                 UpdateBalancesUseCase updateBalances, Clock clock) {
        this.getAllTimeDeposits = getAllTimeDeposits;
        this.updateBalances = updateBalances;
        this.clock = clock;
    }

    @GetMapping
    @Operation(summary = "List all time deposits", description = "Returns every time deposit and its withdrawals. Pageable, with a maximum page size of 500.",
            responses = @ApiResponse(responseCode = "200", description = "Time deposits",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = TimeDepositResponse.class)))))
    public List<TimeDepositResponse> getAllTimeDeposits(
            @RequestParam(defaultValue = "0")
            @io.swagger.v3.oas.annotations.Parameter(description = "Zero-based page index", example = "0")
            int page,
            @RequestParam(defaultValue = "500")
            @io.swagger.v3.oas.annotations.Parameter(description = "Page size; values above 500 are capped", example = "100")
            int size) {
        int boundedPage = Math.max(page, 0);
        int boundedSize = Math.max(1, Math.min(size, 500));
        return getAllTimeDeposits.getAllTimeDeposits(boundedPage, boundedSize)
                .stream().map(TimeDepositResponse::from).toList();
    }

    @PostMapping("/balance-updates")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Update all deposit balances",
            description = "Applies the monthly interest calculation using the supplied date, or today when omitted.",
            responses = @ApiResponse(responseCode = "204", description = "Balances updated"))
    public void updateBalances(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DATE)
            @io.swagger.v3.oas.annotations.Parameter(description = "Calculation date (defaults to today)",
                    example = "2026-12-08") LocalDate asOfDate) {
        updateBalances.updateBalances(asOfDate == null ? LocalDate.now(clock) : asOfDate);
    }

    @Schema(name = "TimeDeposit", description = "A time deposit with its recorded withdrawals")
    public record TimeDepositResponse(
            @Schema(description = "Deposit identifier", example = "1") int id,
            @Schema(description = "Deposit plan", example = "basic") String planType,
            @Schema(description = "Current balance", example = "10000.00") BigDecimal balance,
            @Schema(description = "Date the deposit was opened", example = "2025-01-15") LocalDate openedDate,
            @Schema(description = "Date interest was last applied", example = "2026-11-15", nullable = true)
            LocalDate lastInterestAppliedDate,
            @ArraySchema(arraySchema = @Schema(description = "Withdrawals recorded for the deposit"),
                    schema = @Schema(implementation = WithdrawalResponse.class))
            List<WithdrawalResponse> withdrawals) {
        static TimeDepositResponse from(TimeDeposit deposit) {
            return new TimeDepositResponse(deposit.getId(), deposit.getPlanType(),
                    BigDecimal.valueOf(deposit.getBalance()), deposit.getOpenedDate(),
                    deposit.getLastInterestAppliedDate(), deposit.getWithdrawals().stream()
                    .map(WithdrawalResponse::from).toList());
        }
    }

    @Schema(name = "Withdrawal", description = "A withdrawal associated with a time deposit")
    public record WithdrawalResponse(
            @Schema(description = "Withdrawal identifier", example = "10") int id,
            @Schema(description = "Withdrawal amount", example = "250.00") BigDecimal amount,
            @Schema(description = "Withdrawal date", example = "2025-06-01") LocalDate date) {
        static WithdrawalResponse from(Withdrawal withdrawal) {
            return new WithdrawalResponse(withdrawal.getId(), BigDecimal.valueOf(withdrawal.getAmount()), withdrawal.getDate());
        }
    }
}
