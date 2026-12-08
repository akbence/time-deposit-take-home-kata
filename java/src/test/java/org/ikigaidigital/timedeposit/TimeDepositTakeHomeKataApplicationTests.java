package org.ikigaidigital.timedeposit;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, TimeDepositTakeHomeKataApplicationTests.FixedClockConfiguration.class})
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TimeDepositTakeHomeKataApplicationTests {
    private static final LocalDate EXPLICIT_AS_OF_DATE = LocalDate.of(2026, 12, 8);
    private static final LocalDate FIXED_TODAY = LocalDate.of(2026, 12, 9);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @Order(1)
    void liquibaseSeedsDepositsAndWithdrawalsForGetEndpoint() throws Exception {
        JsonNode deposits = getDeposits();

        assertThat(deposits.size()).isEqualTo(5);
        JsonNode firstDeposit = depositById(deposits, 1);
        assertThat(firstDeposit.get("planType").asText()).isEqualTo("basic");
        assertThat(firstDeposit.get("balance").decimalValue()).isEqualByComparingTo("25000.00");
        assertThat(firstDeposit.get("openedDate").asText()).isEqualTo("2025-01-15");
        assertThat(firstDeposit.get("lastInterestAppliedDate").isNull()).isTrue();
        assertThat(firstDeposit.get("withdrawals").size()).isEqualTo(2);
        JsonNode firstWithdrawal = withdrawalById(firstDeposit.get("withdrawals"), 1);
        assertThat(firstWithdrawal.get("amount").decimalValue())
                .isEqualByComparingTo("1250.00");
        assertThat(firstWithdrawal.get("date").asText()).isEqualTo("2025-04-15");
        JsonNode secondWithdrawal = withdrawalById(firstDeposit.get("withdrawals"), 2);
        assertThat(secondWithdrawal.get("amount").decimalValue())
                .isEqualByComparingTo("500.00");
        assertThat(secondWithdrawal.get("date").asText()).isEqualTo("2025-10-10");
        assertThat(depositById(deposits, 2).get("withdrawals").size()).isEqualTo(1);
        assertThat(depositById(deposits, 3).get("withdrawals").size()).isEqualTo(1);
        assertThat(depositById(deposits, 4).get("withdrawals").size()).isZero();
        assertThat(depositById(deposits, 5).get("withdrawals").size()).isEqualTo(1);
    }

    @Test
    @Order(2)
    void explicitAsOfDateUpdatesDatabaseAndSubsequentGetReturnsLiteralValues() throws Exception {
        mockMvc.perform(post("/api/v1/time-deposits/balance-updates")
                        .param("asOfDate", EXPLICIT_AS_OF_DATE.toString()))
                .andExpect(status().isNoContent());

        JsonNode deposits = getDeposits();
        JsonNode firstDeposit = depositById(deposits, 1);
        assertThat(firstDeposit.get("balance").decimalValue()).isEqualByComparingTo("25020.83");
        assertThat(firstDeposit.get("lastInterestAppliedDate").asText()).isEqualTo("2026-12-08");

        JsonNode secondDeposit = depositById(deposits, 2);
        assertThat(secondDeposit.get("balance").decimalValue()).isEqualByComparingTo("12531.75");
        assertThat(secondDeposit.get("lastInterestAppliedDate").asText()).isEqualTo("2026-12-08");

        JsonNode fourthDeposit = depositById(deposits, 4);
        assertThat(fourthDeposit.get("balance").decimalValue()).isEqualByComparingTo("4500.00");
        assertThat(fourthDeposit.get("lastInterestAppliedDate").isNull()).isTrue();
    }

    @Test
    @Order(3)
    void omittedAsOfDateUsesFixedClockTodayAndPersistsTheUpdatedBalance() throws Exception {
        mockMvc.perform(post("/api/v1/time-deposits/balance-updates"))
                .andExpect(status().isNoContent());

        JsonNode firstDeposit = depositById(getDeposits(), 1);
        assertThat(firstDeposit.get("balance").decimalValue()).isEqualByComparingTo("25041.68");
        assertThat(firstDeposit.get("lastInterestAppliedDate").asText()).isEqualTo("2026-12-09");
    }

    private JsonNode getDeposits() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/time-deposits"))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString());
    }

    private JsonNode depositById(JsonNode deposits, int id) {
        for (JsonNode deposit : deposits) {
            if (deposit.get("id").asInt() == id) {
                return deposit;
            }
        }
        throw new AssertionError("No deposit with id " + id);
    }

    private JsonNode withdrawalById(JsonNode withdrawals, int id) {
        for (JsonNode withdrawal : withdrawals) {
            if (withdrawal.get("id").asInt() == id) {
                return withdrawal;
            }
        }
        throw new AssertionError("No withdrawal with id " + id);
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfiguration {
        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(Instant.parse("2026-12-09T10:00:00Z"), ZoneOffset.UTC);
        }
    }
}
