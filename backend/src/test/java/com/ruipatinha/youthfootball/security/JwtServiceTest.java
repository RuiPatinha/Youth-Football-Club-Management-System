package com.ruipatinha.youthfootball.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.ruipatinha.youthfootball.TestcontainersConfiguration;
import com.ruipatinha.youthfootball.entity.AppUser;
import com.ruipatinha.youthfootball.entity.Club;
import com.ruipatinha.youthfootball.repository.ClubRepository;
import com.ruipatinha.youthfootball.repository.RoleRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.List;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("dev")
@Transactional
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private JwtDecoder jwtDecoder;

    @Autowired
    private ClubRepository clubRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void tokenContainsUserIdClubAndAuthorities() {
        Club club = clubRepository.save(new Club("Jwt Test Club"));
        AppUser user = new AppUser(club, "medic@test.local", "hash", "Test", "Medic");
        user.addRole(roleRepository.findByName("MEDICAL").orElseThrow());
        // Pretend the user is saved so it has an id
        ReflectionTestUtils.setField(user, "id", 42L);

        AccessToken token = jwtService.createToken(user);
        Jwt decoded = jwtDecoder.decode(token.value());

        assertThat(decoded.getSubject()).isEqualTo("42");
        assertThat(decoded.getClaimAsString("email")).isEqualTo("medic@test.local");
        assertThat(decoded.<Number>getClaim("clubId").longValue()).isEqualTo(club.getId());
        List<String> authorities = decoded.getClaimAsStringList(JwtService.AUTHORITIES_CLAIM);
        assertThat(authorities).contains("ROLE_MEDICAL", "MEDICAL_READ").doesNotContain("USER_MANAGE");
        assertThat(decoded.getExpiresAt()).isEqualTo(token.expiresAt().truncatedTo(ChronoUnit.SECONDS));
    }
}
