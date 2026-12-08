package com.langualaxy.repository;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfoService;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.MariaDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;


@Testcontainers
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class TestRepositoryIT {
    @Container
    @ServiceConnection
    static MariaDBContainer<?> mariadb = new MariaDBContainer<>("mariadb:11");
    @Autowired
    Flyway flyway;
    @Autowired
    TestRepository testRepository;
    @Autowired
    TestEntityManager em;
    @Test
    void migrationTest(){
        MigrationInfoService info = flyway.info();
        assertAll(
        () -> assertThat(info.applied()).hasSize(3),
        () -> assertThat(info.applied()).allMatch(m -> m.getState().equals(MigrationState.SUCCESS)),
        () -> assertThat(info.current().getVersion().getVersion()).isEqualTo("3"),
        () -> assertThat(info.pending()).isEmpty()
        );
    }
    @Test
    void repositorySaveAndReadCyrillic(){
        var saved = testRepository.save(new com.langualaxy.entity.Test("Тест ёЁ №"));
        em.flush();
        em.clear();
        var found = testRepository.findById(saved.getId());
        assertAll(
                () -> assertThat(found).isPresent(),
                () -> assertThat(found.get().getTitle()).isEqualTo("Тест ёЁ №")
        );
    }
}
