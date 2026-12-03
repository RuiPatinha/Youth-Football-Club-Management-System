package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.AgeGroup;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AgeGroupRepository extends JpaRepository<AgeGroup, Long> {

    List<AgeGroup> findAllByClubIdOrderByMaxAgeAsc(Long clubId);

    Optional<AgeGroup> findByIdAndClubId(Long id, Long clubId);

    boolean existsByClubIdAndName(Long clubId, String name);
}
