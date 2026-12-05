package com.ruipatinha.youthfootball.dto;

import com.ruipatinha.youthfootball.entity.Player;
import com.ruipatinha.youthfootball.entity.Position;

import java.time.LocalDate;

/** A player in a list. Use PlayerDetailResponse when guardians and history are needed too. */
public record PlayerResponse(
        Long id,
        String firstName,
        String lastName,
        LocalDate dateOfBirth,
        Position position,
        String registrationNumber) {

    public static PlayerResponse from(Player player) {
        return new PlayerResponse(
                player.getId(),
                player.getFirstName(),
                player.getLastName(),
                player.getDateOfBirth(),
                player.getPosition(),
                player.getRegistrationNumber());
    }
}
