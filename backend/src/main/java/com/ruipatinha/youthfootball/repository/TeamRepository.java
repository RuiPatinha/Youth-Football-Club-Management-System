package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.Team;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {

    /** Every team of the club (for users who manage teams). */
    @EntityGraph(attributePaths = {"season", "ageGroup"})
    List<Team> findAllByClubIdOrderByNameAsc(Long clubId);

    /** Only the teams where the user is on the staff (for coaches). */
    @EntityGraph(attributePaths = {"season", "ageGroup"})
    @Query("""
            select distinct t from Team t
            join t.staff s
            where t.club.id = :clubId and s.user.id = :userId
            order by t.name
            """)
    List<Team> findAllAssignedTo(@Param("clubId") Long clubId, @Param("userId") Long userId);

    /** One team with its staff, but only if it belongs to the club. */
    @EntityGraph(attributePaths = {"season", "ageGroup", "staff", "staff.user"})
    Optional<Team> findWithStaffByIdAndClubId(Long id, Long clubId);

    boolean existsBySeasonIdAndName(Long seasonId, String name);
}
