package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.Season;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SeasonRepository extends JpaRepository<Season, Long> {

    List<Season> findAllByClubIdOrderByStartDateDesc(Long clubId);

    Optional<Season> findByIdAndClubId(Long id, Long clubId);

    boolean existsByClubIdAndName(Long clubId, String name);
}
