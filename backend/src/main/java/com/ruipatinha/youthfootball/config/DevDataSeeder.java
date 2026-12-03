package com.ruipatinha.youthfootball.config;

import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.entity.Role;
import com.ruipatinha.youthfootball.repository.AppUserRepository;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.repository.RoleRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Creates a fictional demo club and admin account in development, so you can log in
 * straight away. Runs only with the "dev" profile, and only if the data is missing.
 */
@Component
@Profile("dev")
public class DevDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final SeedProperties seed;
    private final ClubRepository clubRepository;
    private final AppUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public DevDataSeeder(SeedProperties seed, ClubRepository clubRepository, AppUserRepository userRepository,
                         RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.seed = seed;
        this.clubRepository = clubRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!seed.enabled()) {
            return;
        }

        Club club = clubRepository.findByName(seed.clubName())
                .orElseGet(() -> clubRepository.save(new Club(seed.clubName())));

        String adminEmail = AppUser.normalizeEmail(seed.adminEmail());
        if (userRepository.existsByEmail(adminEmail)) {
            return;
        }

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Role ADMIN is missing; check the Flyway migrations"));

        AppUser admin = new AppUser(club, adminEmail, passwordEncoder.encode(seed.adminPassword()), "Demo", "Admin");
        admin.addRole(adminRole);
        userRepository.save(admin);

        log.info("Created demo admin account {} (dev profile only)", adminEmail);
    }
}
