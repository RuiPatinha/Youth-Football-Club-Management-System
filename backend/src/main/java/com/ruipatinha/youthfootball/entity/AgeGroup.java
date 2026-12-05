package com.ruipatinha.youthfootball.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;

/** An age group such as U13. Each season the club creates teams inside its age groups. */
@Entity
@Table(name = "age_group")
public class AgeGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @Column(nullable = false, length = 30)
    private String name;

    @Column(name = "max_age", nullable = false)
    private int maxAge;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected AgeGroup() {
        // Required by JPA
    }

    public AgeGroup(Club club, String name, int maxAge) {
        this.club = club;
        this.name = name;
        this.maxAge = maxAge;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    /**
     * True if the player is young enough for this age group in the given season:
     * on the first day of the season the player must be younger than maxAge.
     * Younger players may always play up.
     */
    public boolean allows(Player player, Season season) {
        return player.ageOn(season.getStartDate()) < maxAge;
    }

    public Long getId() {
        return id;
    }

    public Club getClub() {
        return club;
    }

    public String getName() {
        return name;
    }

    public int getMaxAge() {
        return maxAge;
    }
}
