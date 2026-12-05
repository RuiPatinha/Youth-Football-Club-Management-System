package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.Player;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    /** Every player of the club (for users who manage players). */
    List<Player> findAllByClubIdOrderByLastNameAscFirstNameAsc(Long clubId);

    /** Only players in a squad of a team where the user is on the staff (for coaches). */
    @Query("""
            select distinct p from Player p, SquadMember sm, TeamStaff ts
            where sm.player = p and ts.team = sm.team
              and p.club.id = :clubId and ts.user.id = :userId
            order by p.lastName, p.firstName
            """)
    List<Player> findAllCoachedBy(@Param("clubId") Long clubId, @Param("userId") Long userId);

    @Query("""
            select count(sm) > 0 from SquadMember sm, TeamStaff ts
            where ts.team = sm.team and sm.player.id = :playerId and ts.user.id = :userId
            """)
    boolean isCoachedBy(@Param("playerId") Long playerId, @Param("userId") Long userId);

    Optional<Player> findByIdAndClubId(Long id, Long clubId);

    /** One player with guardians, but only if it belongs to the club. */
    @EntityGraph(attributePaths = {"guardians", "guardians.guardian"})
    Optional<Player> findWithGuardiansByIdAndClubId(Long id, Long clubId);

    boolean existsByClubIdAndRegistrationNumber(Long clubId, String registrationNumber);

    boolean existsByClubIdAndRegistrationNumberAndIdNot(Long clubId, String registrationNumber, Long id);
}
