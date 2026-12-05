package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.Guardian;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GuardianRepository extends JpaRepository<Guardian, Long> {

    Optional<Guardian> findByClubIdAndEmail(Long clubId, String email);
}
