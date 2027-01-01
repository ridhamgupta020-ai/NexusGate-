package com.nexusgate.userservice;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import com.nexusgate.userservice.repository.UserProfileRepository;

@Testcontainers(disabledWithoutDocker=true)
@SpringBootTest
class UserProfileMigrationTest {
 @Container static final PostgreSQLContainer POSTGRES=new PostgreSQLContainer("postgres:17-alpine");
 @DynamicPropertySource static void database(DynamicPropertyRegistry p){p.add("spring.datasource.url",POSTGRES::getJdbcUrl);p.add("spring.datasource.username",POSTGRES::getUsername);p.add("spring.datasource.password",POSTGRES::getPassword);p.add("DB_SCHEMA",()->"userservice");}
 @Autowired UserProfileRepository repository;
 @Test void flywayMigrationCreatedAndSeededTable(){assertTrue(repository.count()>0);}
}
