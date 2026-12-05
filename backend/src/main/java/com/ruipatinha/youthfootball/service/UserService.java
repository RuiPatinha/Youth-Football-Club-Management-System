package com.ruipatinha.youthfootball.service;

import com.ruipatinha.youthfootball.dto.UserRequest;
import com.ruipatinha.youthfootball.dto.UserResponse;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.entity.Role;
import com.ruipatinha.youthfootball.exception.ConflictException;
import com.ruipatinha.youthfootball.exception.InvalidRequestException;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.repository.RoleRepository;
import com.ruipatinha.youthfootball.security.CurrentUser;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Staff accounts of the club, managed by admins. */
@Service
@Transactional(readOnly = true)
public class UserService {

    /** Player and guardian accounts will be created through their own flow later. */
    static final Set<String> STAFF_ROLES = Set.of("ADMIN", "COACH", "MEDICAL");

    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ClubRepository clubRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository userRepository,
                       RoleRepository roleRepository,
                       ClubRepository clubRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.clubRepository = clubRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> list(CurrentUser user) {
        return userRepository.findAllByClubIdOrderByLastNameAscFirstNameAsc(user.clubId()).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse create(CurrentUser user, UserRequest request) {
        String roleName = request.role().trim().toUpperCase(Locale.ROOT);
        if (!STAFF_ROLES.contains(roleName)) {
            throw new InvalidRequestException("Role must be one of " + STAFF_ROLES.stream().sorted().toList());
        }
        String email = AppUser.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email already exists");
        }
        Role role = roleRepository.findByName(roleName).orElseThrow();
        Club club = clubRepository.getReferenceById(user.clubId());

        AppUser account = new AppUser(club, email, passwordEncoder.encode(request.password()),
                request.firstName().trim(), request.lastName().trim());
        account.addRole(role);
        return UserResponse.from(userRepository.save(account));
    }
}
