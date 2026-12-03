package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.AgeGroupRequest;
import com.ruipatinha.youthfootball.dto.AgeGroupResponse;
import com.ruipatinha.youthfootball.entity.AgeGroup;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.exception.ConflictException;
import com.ruipatinha.youthfootball.repository.AgeGroupRepository;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class AgeGroupService {

    private final AgeGroupRepository ageGroupRepository;
    private final ClubRepository clubRepository;

    public AgeGroupService(AgeGroupRepository ageGroupRepository, ClubRepository clubRepository) {
        this.ageGroupRepository = ageGroupRepository;
        this.clubRepository = clubRepository;
    }

    public List<AgeGroupResponse> list(CurrentUser user) {
        return ageGroupRepository.findAllByClubIdOrderByMaxAgeAsc(user.clubId()).stream()
                .map(AgeGroupResponse::from)
                .toList();
    }

    @Transactional
    public AgeGroupResponse create(CurrentUser user, AgeGroupRequest request) {
        String name = request.name().trim();
        if (ageGroupRepository.existsByClubIdAndName(user.clubId(), name)) {
            throw new ConflictException("An age group called '" + name + "' already exists");
        }
        Club club = clubRepository.getReferenceById(user.clubId());
        AgeGroup ageGroup = ageGroupRepository.save(new AgeGroup(club, name, request.maxAge()));
        return AgeGroupResponse.from(ageGroup);
    }
}
