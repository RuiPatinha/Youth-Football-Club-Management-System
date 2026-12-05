package com.ruipatinha.youthfootball.repository;

import com.ruipatinha.youthfootball.entity.AppUser;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    /** Loads the user together with roles and permissions in one query (needed for login). */
    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<AppUser> findWithRolesByEmail(String email);

    @EntityGraph(attributePaths = {"roles", "roles.permissions"})
    Optional<AppUser> findWithRolesById(Long id);

    boolean existsByEmail(String email);

    /** All users of a club with their roles, for the admin's user list. */
    @EntityGraph(attributePaths = {"roles"})
    List<AppUser> findAllByClubIdOrderByLastNameAscFirstNameAsc(Long clubId);
}
