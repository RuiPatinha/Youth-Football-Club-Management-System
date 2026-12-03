package com.ruipatinha.youthfootball.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

/** One staff member assigned to one team in one role. */
@Entity
@Table(name = "team_staff")
public class TeamStaff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Enumerated(EnumType.STRING)
    @Column(name = "staff_role", nullable = false, length = 30)
    private StaffRole staffRole;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected TeamStaff() {
        // Required by JPA
    }

    TeamStaff(Team team, AppUser user, StaffRole staffRole) {
        this.team = team;
        this.user = user;
        this.staffRole = staffRole;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public AppUser getUser() {
        return user;
    }

    public StaffRole getStaffRole() {
        return staffRole;
    }
}
