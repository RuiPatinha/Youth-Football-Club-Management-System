package com.ruipatinha.youthfootball.exception;

/**
 * Thrown when a login fails. The message is the same for every reason (unknown email,
 * wrong password, disabled account), so attackers cannot find out which emails exist.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password");
    }
}
