package com.ruipatinha.youthfootball.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** A team in one season and age group, for example "U13 A" in 2026/27. */
@Entity
@Table(name = "team")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "club_id", nullable = false)
    private Club club;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "season_id", nullable = false)
    private Season season;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "age_group_id", nullable = false)
    private AgeGroup ageGroup;

    @Column(nullable = false, length = 60)
    private String name;

    @OneToMany(mappedBy = "team", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TeamStaff> staff = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Team() {
        // Required by JPA
    }

    public Team(Season season, AgeGroup ageGroup, String name) {
        this.club = season.getClub();
        this.season = season;
        this.ageGroup = ageGroup;
        this.name = name;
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

    public TeamStaff assignStaff(AppUser user, StaffRole role) {
        TeamStaff assignment = new TeamStaff(this, user, role);
        staff.add(assignment);
        return assignment;
    }

    public boolean hasStaff(AppUser user, StaffRole role) {
        return staff.stream().anyMatch(s -> s.getUser().getId().equals(user.getId()) && s.getStaffRole() == role);
    }

    public void removeStaff(TeamStaff assignment) {
        staff.remove(assignment);
    }

    public Long getId() {
        return id;
    }

    public Club getClub() {
        return club;
    }

    public Season getSeason() {
        return season;
    }

    public AgeGroup getAgeGroup() {
        return ageGroup;
    }

    public String getName() {
        return name;
    }

    public List<TeamStaff> getStaff() {
        return staff;
    }
}
