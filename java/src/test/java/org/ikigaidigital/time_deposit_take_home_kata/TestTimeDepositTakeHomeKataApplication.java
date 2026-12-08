package org.ikigaidigital.time_deposit_take_home_kata;

import org.ikigaidigital.TimeDepositTakeHomeKataApplication;
import org.springframework.boot.SpringApplication;

public class TestTimeDepositTakeHomeKataApplication {

	public static void main(String[] args) {
		SpringApplication.from(TimeDepositTakeHomeKataApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
