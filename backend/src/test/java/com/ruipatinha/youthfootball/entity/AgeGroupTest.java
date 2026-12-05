package com.ruipatinha.youthfootball.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

/** The age group rule: on the first day of the season the player must be younger than maxAge. */
class AgeGroupTest {

    private final Club club = new Club("Test Club");
    private final Season season = new Season(club, "2026/27", LocalDate.of(2026, 8, 1), LocalDate.of(2027, 6, 30));
    private final AgeGroup u13 = new AgeGroup(club, "U13", 13);

    @Test
    void playerStillTwelveOnFirstDayIsAllowed() {
        assertThat(u13.allows(playerBornOn(2013, 8, 2), season)).isTrue();
    }

    @Test
    void playerTurningThirteenOnFirstDayIsNotAllowed() {
        assertThat(u13.allows(playerBornOn(2013, 8, 1), season)).isFalse();
    }

    @Test
    void youngerPlayerMayPlayUp() {
        assertThat(u13.allows(playerBornOn(2017, 1, 1), season)).isTrue();
    }

    private Player playerBornOn(int year, int month, int day) {
        return new Player(club, "Test", "Player", LocalDate.of(year, month, day));
    }
}
