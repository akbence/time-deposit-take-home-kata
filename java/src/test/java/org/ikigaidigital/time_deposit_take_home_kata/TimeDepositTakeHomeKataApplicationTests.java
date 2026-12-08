package org.ikigaidigital.time_deposit_take_home_kata;

import org.ikigaidigital.timedeposit.application.port.in.GetAllTimeDepositsUseCase;
import org.ikigaidigital.timedeposit.application.port.in.UpdateBalancesUseCase;
import org.ikigaidigital.timedeposit.domain.model.TimeDeposit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TimeDepositTakeHomeKataApplicationTests {
	@Autowired
	private GetAllTimeDepositsUseCase getAllTimeDeposits;

	@Autowired
	private UpdateBalancesUseCase updateBalances;

	@Test
	void loadsDepositsAndWithdrawalsAndPersistsUpdatedBalances() {
		List<TimeDeposit> deposits = getAllTimeDeposits.getAllTimeDeposits();
		assertThat(deposits).hasSize(5);
		assertThat(deposits.stream().mapToInt(deposit -> deposit.getWithdrawals().size()).sum())
				.isEqualTo(5);

		LocalDate asOfDate = LocalDate.of(2026, 12, 8);
		updateBalances.updateBalances(asOfDate);

		TimeDeposit updated = getAllTimeDeposits.getAllTimeDeposits().stream()
				.filter(deposit -> deposit.getId() == 1)
				.findFirst().orElseThrow();
		assertThat(updated.getBalance()).isEqualTo(25_020.83);
		assertThat(updated.getLastInterestAppliedDate()).isEqualTo(asOfDate);
	}

}
