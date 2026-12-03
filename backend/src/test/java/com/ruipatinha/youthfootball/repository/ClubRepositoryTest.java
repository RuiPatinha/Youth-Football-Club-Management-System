package com.ruipatinha.youthfootball.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.ruipatinha.youthfootball.TestcontainersConfiguration;
import com.ruipatinha.youthfootball.entity.Club;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** Runs against a real PostgreSQL 18 in Docker, with the Flyway migrations applied. */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
class ClubRepositoryTest {

    @Autowired
    private ClubRepository clubRepository;

    @Test
    void savesAndFindsClubByName() {
        Club club = new Club("Test Football Academy");
        club.setShortName("TFA");

        clubRepository.saveAndFlush(club);

        Club found = clubRepository.findByName("Test Football Academy").orElseThrow();
        assertThat(found.getId()).isNotNull();
        assertThat(found.getShortName()).isEqualTo("TFA");
        assertThat(found.getCreatedAt()).isNotNull();
    }
}
