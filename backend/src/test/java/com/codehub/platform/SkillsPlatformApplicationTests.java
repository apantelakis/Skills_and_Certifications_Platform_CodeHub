package com.codehub.platform;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Starting the context runs the Flyway migrations and then Hibernate's schema validation,
 * so this test fails if any entity and the SQL schema disagree.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class SkillsPlatformApplicationTests {

    @Test
    void contextLoadsAndSchemaMatchesEntities() {
    }
}
