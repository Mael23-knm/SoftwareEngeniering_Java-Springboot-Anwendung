package de.hda.fbi.efussgaengerzone.domain.usecase;



import de.hda.fbi.efussgaengerzone.adapter.SecurePasswordValidatorImpl;
import de.hda.fbi.efussgaengerzone.domain.usecase.abstractions.SecurePasswordValidator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SecurePasswordValidatorImplTest {

    private final SecurePasswordValidator validator = new SecurePasswordValidatorImpl();

    @Test
    void testValidPassword_1() {
        String password = "9.RuCPAK,pU@.-pT";
        boolean result = validator.isPasswordSecure(password);
        assertTrue(result, "Passwort 1 sollte gültig sein");
    }

    @Test
    void testInvalidPassword_2() {
        String password = "F%%5r3N~GxxxLp')";
        boolean result = validator.isPasswordSecure(password);
        assertFalse(result, "Passwort 2 sollte ungültig sein (wegen 'xxx')");
    }
    @Test
    void testPasswordWithWhitespace() {
        String password = "Abc 1234"; // enthält ein Leerzeichen
        boolean result = validator.isPasswordSecure(password);
        assertFalse(result, "Passwörter mit Leerzeichen sollten ungültig sein");
    }
}

