package com.auth.api.framework.shared.config;

import com.auth.api.framework.support.TestcontainersConfiguration;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/** Sobe a aplicação com o perfil de produção: um valor inválido nele só apareceria no deploy. */
@SpringBootTest(properties = "BLACK_LIST_ENABLED=false")
@ActiveProfiles("production")
@Import(TestcontainersConfiguration.class)
class ProductionProfileTest {

    @Autowired
    DataSource dataSource;

    @Test
    void startsWithASmallConnectionPool() {
        HikariDataSource hikari = (HikariDataSource) dataSource;

        assertThat(hikari.getMaximumPoolSize()).isEqualTo(3);
        assertThat(hikari.getMinimumIdle()).isEqualTo(1);
        assertThat(hikari.getIdleTimeout()).isEqualTo(TimeUnit.SECONDS.toMillis(60));
    }
}
