package de.hda.fbi.efussgaengerzone.adapter;

import de.hda.fbi.efussgaengerzone.domain.usecase.abstractions.SecurePasswordValidator;
import org.passay.*;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@Primary
public class SecurePasswordValidatorImpl implements SecurePasswordValidator {

    private static final PasswordValidator validator = new PasswordValidator(Arrays.asList(
            new LengthRule(8, 16),
            new CharacterRule(EnglishCharacterData.UpperCase, 1),
            new CharacterRule(EnglishCharacterData.LowerCase, 1),
            new CharacterRule(EnglishCharacterData.Digit, 1),
            new IllegalSequenceRule(EnglishSequenceData.Alphabetical, 5, false),
            new IllegalSequenceRule(EnglishSequenceData.Numerical, 5, false),
            new IllegalSequenceRule(EnglishSequenceData.USQwerty, 5, false),
            new WhitespaceRule(),
            new IllegalRegexRule("(.)\\1{2,}") // keine aaa, 111 usw.
    ));

    @Override
    public boolean isPasswordSecure(String password) {
        RuleResult result = validator.validate(new PasswordData(password));
        if (result.isValid()) {
            return true;
        }

        // Fehlerausgabe zur Diagnose (optional: Log statt Print)
        System.out.println("Ungültiges Passwort wegen:");
        List<String> messages = validator.getMessages(result);
        for (String msg : messages) {
            System.out.println(" - " + msg);
        }

        return false;
    }
}