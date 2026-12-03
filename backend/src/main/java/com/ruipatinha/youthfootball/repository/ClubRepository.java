package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.Club;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClubRepository extends JpaRepository<Club, Long> {

    Optional<Club> findByName(String name);
}
