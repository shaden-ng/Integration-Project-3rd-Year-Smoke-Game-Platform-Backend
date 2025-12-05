package be.kdg.gameplatformbackend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestContainerConfig.class)
@SpringBootTest
class GamePlatformBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
