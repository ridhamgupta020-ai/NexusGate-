package com.nexusgate.orderservice;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import com.nexusgate.orderservice.repository.CustomerOrderRepository;

@Testcontainers(disabledWithoutDocker=true)
@SpringBootTest
class CustomerOrderMigrationTest {
 @Container static final PostgreSQLContainer POSTGRES=new PostgreSQLContainer("postgres:17-alpine");
 @DynamicPropertySource static void database(DynamicPropertyRegistry p){p.add("spring.datasource.url",POSTGRES::getJdbcUrl);p.add("spring.datasource.username",POSTGRES::getUsername);p.add("spring.datasource.password",POSTGRES::getPassword);p.add("DB_SCHEMA",()->"orderservice");}
 @Autowired CustomerOrderRepository repository;
 @Test void flywayMigrationCreatedAndSeededTable(){assertTrue(repository.count()>0);}
}
