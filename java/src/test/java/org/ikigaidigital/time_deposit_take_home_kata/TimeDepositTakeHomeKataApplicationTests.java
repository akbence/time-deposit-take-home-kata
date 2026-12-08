package org.ikigaidigital.time_deposit_take_home_kata;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class TimeDepositTakeHomeKataApplicationTests {

	@Test
	void contextLoads() {
	}

}
