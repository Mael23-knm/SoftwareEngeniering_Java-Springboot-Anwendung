package de.hda.fbi.efussgaengerzone.adapter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.passay.PasswordData;
import org.passay.RuleResult;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SecurePasswordValidatorImplTest {
    SecurePasswordValidatorImpl securePasswordValidatorImpl;

    @BeforeEach
    void setUp() {
        securePasswordValidatorImpl = new SecurePasswordValidatorImpl();
    }

    @Test
    void isPasswordSecureTrue() {
        Stream.of("9.RuCPAK,pU@.-pT")
                .forEach(item -> {
                    assertTrue(securePasswordValidatorImpl.isPasswordSecure(item));
                });
    }

    @Test
    void isPasswordSecureFalse() {
        Stream.of("F%%5r3N~GxxxLp")
                .forEach(item -> {
                    assertFalse(securePasswordValidatorImpl.isPasswordSecure(item));
                });
    }
}