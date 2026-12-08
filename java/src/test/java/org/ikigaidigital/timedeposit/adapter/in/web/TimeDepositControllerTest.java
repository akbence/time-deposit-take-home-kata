package org.ikigaidigital.timedeposit.adapter.in.web;

import org.ikigaidigital.timedeposit.application.port.in.GetAllTimeDepositsUseCase;
import org.ikigaidigital.timedeposit.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.ikigaidigital.timedeposit.domain.model.Withdrawal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimeDepositController.class)
@Import(TimeDepositControllerTest.FixedClockConfiguration.class)
class TimeDepositControllerTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 8);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetAllTimeDepositsUseCase getAllTimeDeposits;

    @MockitoBean
    private UpdateBalancesUseCase updateBalances;

    @Test
    void getAllTimeDepositsReturnsSpecifiedDepositFieldsAndWithdrawals() throws Exception {
        when(getAllTimeDeposits.getAllTimeDeposits(0, 500)).thenReturn(List.of(new TimeDeposit(
                7, "premium", 1234.50, LocalDate.of(2025, 1, 15),
                LocalDate.of(2026, 11, 15),
                List.of(new Withdrawal(12, 25.75, LocalDate.of(2025, 6, 1))))));

        mockMvc.perform(get("/api/v1/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].planType").value("premium"))
                .andExpect(jsonPath("$[0].balance").value(1234.50))
                .andExpect(jsonPath("$[0].openedDate").value("2025-01-15"))
                .andExpect(jsonPath("$[0].lastInterestAppliedDate").value("2026-11-15"))
                .andExpect(jsonPath("$[0].withdrawals[0].id").value(12))
                .andExpect(jsonPath("$[0].withdrawals[0].amount").value(25.75))
                .andExpect(jsonPath("$[0].withdrawals[0].date").value("2025-06-01"))
                .andExpect(jsonPath("$[0].size()").value(6))
                .andExpect(jsonPath("$[0].withdrawals[0].size()").value(3));

        verify(getAllTimeDeposits).getAllTimeDeposits(0, 500);
    }

    @Test
    void getAllTimeDepositsCapsRequestedPageSizeAtFiveHundred() throws Exception {
        when(getAllTimeDeposits.getAllTimeDeposits(2, 500)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/time-deposits").param("page", "2").param("size", "750"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());

        verify(getAllTimeDeposits).getAllTimeDeposits(2, 500);
    }

    @Test
    void updateBalancesUsesProvidedAsOfDate() throws Exception {
        LocalDate asOfDate = LocalDate.of(2026, 10, 31);

        mockMvc.perform(post("/api/v1/time-deposits/balance-updates")
                        .param("asOfDate", asOfDate.toString()))
                .andExpect(status().isNoContent());

        verify(updateBalances).updateBalances(asOfDate);
    }

    @Test
    void updateBalancesDefaultsAsOfDateToTodayFromClock() throws Exception {
        mockMvc.perform(post("/api/v1/time-deposits/balance-updates"))
                .andExpect(status().isNoContent());

        verify(updateBalances).updateBalances(TODAY);
    }

    static class FixedClockConfiguration {
        @Bean
        Clock testClock() {
            return Clock.fixed(Instant.parse("2026-12-08T10:00:00Z"), ZoneOffset.UTC);
        }
    }
}
