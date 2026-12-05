package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.SquadMember;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SquadMemberRepository extends JpaRepository<SquadMember, Long> {

    @EntityGraph(attributePaths = {"player"})
    List<SquadMember> findAllByTeamIdOrderByPlayerLastNameAscPlayerFirstNameAsc(Long teamId);

    /** The player's history: every team they were in, newest season first. */
    @EntityGraph(attributePaths = {"team", "team.season"})
    List<SquadMember> findAllByPlayerIdOrderByTeamSeasonStartDateDesc(Long playerId);

    Optional<SquadMember> findByTeamIdAndPlayerId(Long teamId, Long playerId);

    boolean existsByPlayerIdAndTeamSeasonId(Long playerId, Long seasonId);
}
