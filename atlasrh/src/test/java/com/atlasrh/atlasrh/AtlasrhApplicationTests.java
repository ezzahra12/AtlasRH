package com.atlasrh.atlasrh;

import com.atlasrh.AtlasrhApplication;
import com.atlasrh.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = AtlasrhApplication.class)
@Import(PostgresTestConfiguration.class)
@ActiveProfiles("test")
class AtlasrhApplicationTests {

	@Test
	void contextLoads() {
	}

}
