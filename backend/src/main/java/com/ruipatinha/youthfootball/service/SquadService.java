package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.PlayerResponse;
import com.ruipatinha.youthfootball.dto.SquadRequest;
import com.ruipatinha.youthfootball.entity.Player;
import com.ruipatinha.youthfootball.entity.SquadMember;
import com.ruipatinha.youthfootball.entity.Team;
import com.ruipatinha.youthfootball.exception.ConflictException;
import com.ruipatinha.youthfootball.exception.InvalidRequestException;
import com.ruipatinha.youthfootball.exception.ResourceNotFoundException;
import com.ruipatinha.youthfootball.repository.PlayerRepository;
import com.ruipatinha.youthfootball.repository.SquadMemberRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * The players in each team's squad.
 *
 * <p>Rules: a player is in at most one team per season, and must be young enough
 * for the team's age group (see {@link com.ruipatinha.youthfootball.entity.AgeGroup#allows}).
 */
@Service
@Transactional(readOnly = true)
public class SquadService {

    private final TeamAccess teamAccess;
    private final PlayerRepository playerRepository;
    private final SquadMemberRepository squadMemberRepository;

    public SquadService(TeamAccess teamAccess,
                        PlayerRepository playerRepository,
                        SquadMemberRepository squadMemberRepository) {
        this.teamAccess = teamAccess;
        this.playerRepository = playerRepository;
        this.squadMemberRepository = squadMemberRepository;
    }

    public List<PlayerResponse> list(CurrentUser user, Long teamId) {
        Team team = teamAccess.findVisible(user, teamId);
        return squadMemberRepository.findAllByTeamIdOrderByPlayerLastNameAscPlayerFirstNameAsc(team.getId()).stream()
                .map(member -> PlayerResponse.from(member.getPlayer()))
                .toList();
    }

    @Transactional
    public PlayerResponse add(CurrentUser user, Long teamId, SquadRequest request) {
        Team team = teamAccess.findInClub(user, teamId);
        Player player = playerRepository.findByIdAndClubId(request.playerId(), user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Player", request.playerId()));

        if (squadMemberRepository.existsByPlayerIdAndTeamSeasonId(player.getId(), team.getSeason().getId())) {
            throw new ConflictException("The player is already in a team in " + team.getSeason().getName());
        }
        if (!team.getAgeGroup().allows(player, team.getSeason())) {
            throw new InvalidRequestException("The player is too old for " + team.getAgeGroup().getName()
                    + " in " + team.getSeason().getName());
        }
        squadMemberRepository.save(new SquadMember(team, player));
        return PlayerResponse.from(player);
    }

    @Transactional
    public void remove(CurrentUser user, Long teamId, Long playerId) {
        Team team = teamAccess.findInClub(user, teamId);
        SquadMember member = squadMemberRepository.findByTeamIdAndPlayerId(team.getId(), playerId)
                .orElseThrow(() -> new ResourceNotFoundException("Squad player", playerId));
        squadMemberRepository.delete(member);
    }
}
