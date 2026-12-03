package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.SeasonRequest;
import com.ruipatinha.youthfootball.dto.SeasonResponse;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.entity.Season;
import com.ruipatinha.youthfootball.exception.ConflictException;
import com.ruipatinha.youthfootball.exception.InvalidRequestException;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.repository.SeasonRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SeasonService {

    private final SeasonRepository seasonRepository;
    private final ClubRepository clubRepository;

    public SeasonService(SeasonRepository seasonRepository, ClubRepository clubRepository) {
        this.seasonRepository = seasonRepository;
        this.clubRepository = clubRepository;
    }

    public List<SeasonResponse> list(CurrentUser user) {
        return seasonRepository.findAllByClubIdOrderByStartDateDesc(user.clubId()).stream()
                .map(SeasonResponse::from)
                .toList();
    }

    @Transactional
    public SeasonResponse create(CurrentUser user, SeasonRequest request) {
        String name = request.name().trim();
        if (!request.startDate().isBefore(request.endDate())) {
            throw new InvalidRequestException("The season must start before it ends");
        }
        if (seasonRepository.existsByClubIdAndName(user.clubId(), name)) {
            throw new ConflictException("A season called '" + name + "' already exists");
        }
        Club club = clubRepository.getReferenceById(user.clubId());
        Season season = seasonRepository.save(new Season(club, name, request.startDate(), request.endDate()));
        return SeasonResponse.from(season);
    }
}
