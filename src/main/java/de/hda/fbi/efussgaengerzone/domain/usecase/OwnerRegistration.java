package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.owner.Owner;
import de.hda.fbi.efussgaengerzone.domain.model.owner.OwnerRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.usecase.abstractions.SecurePasswordValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class OwnerRegistration {

    private static final Logger LOG = LoggerFactory.getLogger(OwnerRegistration.class);

    private final OwnerRepository ownerRepository;
    private final ShopOrganization shopOrganization;
    private final ShopBrowsing shopBrowsing;
    private final SecurePasswordValidator passwordValidator;

    public OwnerRegistration(
            OwnerRepository ownerRepository,
            ShopOrganization shopOrganization,
            ShopBrowsing shopBrowsing,
            SecurePasswordValidator passwordValidator
    ) {
        this.ownerRepository = ownerRepository;
        this.shopOrganization = shopOrganization;
        this.shopBrowsing = shopBrowsing;
        this.passwordValidator = passwordValidator;
        LOG.info("OwnerRegistration Service initialisiert");
    }

    public Owner findByEmail(String email) {
        LOG.debug("findByEmail() aufgerufen mit: {}", email);
        Owner owner = ownerRepository.find(email);
        if (owner != null) {
            LOG.info("Owner gefunden: {}", email);
        } else {
            LOG.warn("Kein Owner gefunden für: {}", email);
        }
        return owner;
    }

    public Owner register(Owner owner, String shopName)
            throws InsecurePasswordException, OwnerAlreadyExistsException {

        LOG.info("Registrierungsversuch für Owner: {}", owner.email());

        if (!passwordValidator.isPasswordSecure(owner.password())) {
            LOG.warn("Unsicheres Passwort bei Registrierung für Owner: {}", owner.email());
            throw new InsecurePasswordException("Das Passwort erfüllt nicht die Sicherheitsanforderungen.");
        }

        Owner existing = ownerRepository.find(owner.email());
        if (existing != null) {
            LOG.warn("Owner mit E-Mail {} existiert bereits", owner.email());
            throw new OwnerAlreadyExistsException("Owner mit dieser E-Mail existiert bereits.");
        }

        ownerRepository.save(owner);
        LOG.info("Owner erfolgreich registriert: {}", owner.email());

        Shop shop = new Shop(
                UUID.randomUUID(),
                shopName,
                "",
                Set.of(),
                null,
                Set.of(),
                true,
                15,
                owner.email()
        );

        shopOrganization.createShop(shop);
        LOG.info("Shop '{}' wurde für Owner {} erstellt", shopName, owner.email());

        return owner;
    }

    public boolean login(String username, String password) {
        LOG.debug("Loginversuch für Benutzer: {}", username);
        Set<Owner> owners = ownerRepository.findPredicate(
                owner -> owner.email().equals(username) && owner.password().equals(password));

        if (owners.isEmpty()) {
            LOG.info("Login fehlgeschlagen für Benutzer: {}", username);
        } else {
            LOG.info("Login erfolgreich für Benutzer: {}", username);
        }

        return !owners.isEmpty();
    }

    public void updateOwner(String oldEmail, String newEmail, String newName) {
        LOG.debug("updateOwner() aufgerufen mit oldEmail={}, newEmail={}, newName={}",
                oldEmail, newEmail, newName);

    }
}
