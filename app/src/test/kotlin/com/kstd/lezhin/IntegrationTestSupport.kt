package com.kstd.lezhin

import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.MySQLContainer

@SpringBootTest
abstract class IntegrationTestSupport {
    @Autowired lateinit var jdbcTemplate: JdbcTemplate

    /** 각 테스트가 시드 기준선(코인 900, 보유 0, 응모 없음)에서 시작하도록 커밋된 상태를 초기화한다.
     *  동시성 테스트는 실제 커밋이 일어나 @Transactional 롤백으로 격리할 수 없으므로 명시적으로 리셋한다. */
    @BeforeEach
    fun resetSeedBaseline() {
        jdbcTemplate.execute("DELETE FROM entry")
        jdbcTemplate.update("UPDATE member_coin_holding SET held = 0, applied = 0")
        jdbcTemplate.update("UPDATE coin_inventory SET remaining = total WHERE id = 1")
    }

    companion object {
        val mysql: MySQLContainer<*> = MySQLContainer("mysql:8.0")
            .withDatabaseName("lezhin")
            .also { it.start() }

        @JvmStatic
        @DynamicPropertySource
        fun overrideDataSourceProperties(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url") { mysql.jdbcUrl }
            registry.add("spring.datasource.username") { mysql.username }
            registry.add("spring.datasource.password") { mysql.password }
        }
    }
}
