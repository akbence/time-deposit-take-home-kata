package org.ikigaidigital.timedeposit;

import org.ikigaidigital.TimeDepositTakeHomeKataApplication;
import org.springframework.boot.SpringApplication;

public class TestTimeDepositTakeHomeKataApplication {

	public static void main(String[] args) {
		SpringApplication.from(TimeDepositTakeHomeKataApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
