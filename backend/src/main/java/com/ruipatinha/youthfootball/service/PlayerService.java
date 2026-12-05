package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.GuardianRequest;
import com.ruipatinha.youthfootball.dto.GuardianResponse;
import com.ruipatinha.youthfootball.dto.PlayerDetailResponse;
import com.ruipatinha.youthfootball.dto.PlayerRequest;
import com.ruipatinha.youthfootball.dto.PlayerResponse;
import com.ruipatinha.youthfootball.dto.SquadHistoryResponse;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.entity.Guardian;
import com.ruipatinha.youthfootball.entity.Player;
import com.ruipatinha.youthfootball.entity.PlayerGuardian;
import com.ruipatinha.youthfootball.exception.ConflictException;
import com.ruipatinha.youthfootball.exception.ResourceNotFoundException;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.repository.GuardianRepository;
import com.ruipatinha.youthfootball.repository.PlayerRepository;
import com.ruipatinha.youthfootball.repository.SquadMemberRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;
import com.ruipatinha.youthfootball.security.Permissions;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Players and their guardians.
 *
 * <p>Access rule: users with PLAYER_MANAGE see every player of their club. Everyone else
 * (coaches) only sees players in the squad of a team where they are on the staff.
 * A player the user may not see is reported as "not found".
 */
@Service
@Transactional(readOnly = true)
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final GuardianRepository guardianRepository;
    private final SquadMemberRepository squadMemberRepository;
    private final ClubRepository clubRepository;

    public PlayerService(PlayerRepository playerRepository,
                         GuardianRepository guardianRepository,
                         SquadMemberRepository squadMemberRepository,
                         ClubRepository clubRepository) {
        this.playerRepository = playerRepository;
        this.guardianRepository = guardianRepository;
        this.squadMemberRepository = squadMemberRepository;
        this.clubRepository = clubRepository;
    }

    public List<PlayerResponse> list(CurrentUser user) {
        List<Player> players = user.has(Permissions.PLAYER_MANAGE)
                ? playerRepository.findAllByClubIdOrderByLastNameAscFirstNameAsc(user.clubId())
                : playerRepository.findAllCoachedBy(user.clubId(), user.userId());
        return players.stream().map(PlayerResponse::from).toList();
    }

    public PlayerDetailResponse get(CurrentUser user, Long playerId) {
        Player player = playerRepository.findWithGuardiansByIdAndClubId(playerId, user.clubId())
                .filter(p -> user.has(Permissions.PLAYER_MANAGE) || playerRepository.isCoachedBy(p.getId(), user.userId()))
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

        List<SquadHistoryResponse> history = squadMemberRepository
                .findAllByPlayerIdOrderByTeamSeasonStartDateDesc(playerId).stream()
                .map(SquadHistoryResponse::from)
                .toList();
        return PlayerDetailResponse.from(player, history);
    }

    @Transactional
    public PlayerResponse create(CurrentUser user, PlayerRequest request) {
        String registrationNumber = blankToNull(request.registrationNumber());
        if (registrationNumber != null
                && playerRepository.existsByClubIdAndRegistrationNumber(user.clubId(), registrationNumber)) {
            throw duplicateRegistration(registrationNumber);
        }
        Club club = clubRepository.getReferenceById(user.clubId());
        Player player = new Player(club, request.firstName().trim(), request.lastName().trim(), request.dateOfBirth());
        player.setPosition(request.position());
        player.setRegistrationNumber(registrationNumber);
        return PlayerResponse.from(playerRepository.save(player));
    }

    @Transactional
    public PlayerResponse update(CurrentUser user, Long playerId, PlayerRequest request) {
        Player player = findInClub(user, playerId);
        String registrationNumber = blankToNull(request.registrationNumber());
        if (registrationNumber != null && playerRepository
                .existsByClubIdAndRegistrationNumberAndIdNot(user.clubId(), registrationNumber, playerId)) {
            throw duplicateRegistration(registrationNumber);
        }
        player.setFirstName(request.firstName().trim());
        player.setLastName(request.lastName().trim());
        player.setDateOfBirth(request.dateOfBirth());
        player.setPosition(request.position());
        player.setRegistrationNumber(registrationNumber);
        return PlayerResponse.from(player);
    }

    @Transactional
    public GuardianResponse addGuardian(CurrentUser user, Long playerId, GuardianRequest request) {
        Player player = playerRepository.findWithGuardiansByIdAndClubId(playerId, user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));

        // Brothers and sisters share one guardian record, found by email.
        String email = AppUser.normalizeEmail(request.email());
        Guardian guardian = guardianRepository.findByClubIdAndEmail(user.clubId(), email)
                .orElseGet(() -> guardianRepository.save(new Guardian(
                        player.getClub(),
                        request.firstName().trim(),
                        request.lastName().trim(),
                        email,
                        blankToNull(request.phone()))));

        if (player.hasGuardian(guardian)) {
            throw new ConflictException("This guardian is already linked to the player");
        }
        PlayerGuardian link = player.addGuardian(guardian, request.relationship());
        playerRepository.flush();
        return GuardianResponse.from(link);
    }

    private Player findInClub(CurrentUser user, Long playerId) {
        return playerRepository.findByIdAndClubId(playerId, user.clubId())
                .orElseThrow(() -> new ResourceNotFoundException("Player", playerId));
    }

    private static ConflictException duplicateRegistration(String registrationNumber) {
        return new ConflictException("A player with registration number '" + registrationNumber + "' already exists");
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
