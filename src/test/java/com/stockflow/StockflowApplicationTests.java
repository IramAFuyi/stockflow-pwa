
package com.stockflow;

import com.stockflow.config.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = {
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"stockflow.demo-data=false",
		"stockflow.admin.username=testadmin",
		"stockflow.admin.password=TestAdmin2026!",
		"stockflow.admin.full-name=Test Administrator",
		"stockflow.operator.password=",
		"stockflow.push.public-key=",
		"stockflow.push.private-key=",
		"stockflow.push.subject="
})
class StockflowApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
	}

	@Test
	void shouldConnectToTestDatabase() {

		String database = jdbcTemplate.queryForObject(
				"SELECT current_database()",
				String.class);

		assertEquals("stockflow_test", database);
	}
}
