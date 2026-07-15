package com.shrnk.backend;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    MySQLContainer<?> mysqlContainer() {
        // Pin to the MySQL 8 line to match production. `mysql:latest` drifted to
        // MySQL 9.x, where Testcontainers' legacy default my.cnf (innodb_log_file_size)
        // is rejected and the container aborts on startup.
        return new MySQLContainer<>(DockerImageName.parse("mysql:8"));
    }

}
