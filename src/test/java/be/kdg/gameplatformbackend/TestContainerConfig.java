package be.kdg.gameplatformbackend;

import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

@Configuration
public class TestContainerConfig {

    @Bean
    @ServiceConnection
    RabbitMQContainer rabbitMQContainer(){
        return new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-management"))
                .withAdminPassword("guest");
    }

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgreSQLContainer() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgres:18.1"))
                .withDatabaseName("testdb")
                .withUsername("user")
                .withPassword("password");
    }

}