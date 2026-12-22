package com.capital.captialsbank;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.profiles.active=test",
		"spring.config.import=optional:configserver:",
		"build.version=1.0.0-test"
})
class CaptialsbankApplicationTests {

	@Test
	void contextLoads() {
	}

}
