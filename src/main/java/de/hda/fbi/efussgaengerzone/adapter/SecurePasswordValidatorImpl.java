package de.hda.fbi.efussgaengerzone.adapter;

import de.hda.fbi.efussgaengerzone.domain.usecase.abstractions.SecurePasswordValidator;
import org.passay.*;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class SecurePasswordValidatorImpl implements SecurePasswordValidator {
    private static final PasswordValidator PASSWORD_VALIDATOR = new PasswordValidator(
        new LengthRule(8,16),
        new CharacterRule(EnglishCharacterData.UpperCase, 1),
        new CharacterRule(EnglishCharacterData.LowerCase, 1),
        new CharacterRule(EnglishCharacterData.Digit, 1),
        new WhitespaceRule(),
        new IllegalSequenceRule(EnglishSequenceData.USQwerty, 5, false),
        new IllegalSequenceRule(EnglishSequenceData.Alphabetical, 5, false),
        new IllegalSequenceRule(EnglishSequenceData.Numerical, 5, false),
        new RepeatCharacterRegexRule(3)
    );

    @Override
    public boolean isPasswordSecure(String password) {
        RuleResult result = PASSWORD_VALIDATOR.validate(new PasswordData(password));
        return result.isValid();
    }
}
