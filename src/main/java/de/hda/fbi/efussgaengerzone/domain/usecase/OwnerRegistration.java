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

    public OwnerRegistration(OwnerRepository ownerRepository, ShopOrganization shopOrganization, ShopBrowsing shopBrowsing, SecurePasswordValidator passwordValidator) {
        this.ownerRepository = ownerRepository;
        this.shopOrganization = shopOrganization;
        this.shopBrowsing = shopBrowsing;
        this.passwordValidator = passwordValidator;
    }

    public Owner findByEmail(String email) {
        LOG.info("Looking up owner {}", email);
        return ownerRepository.find(email);
    }

    public Owner register(Owner owner, String shopName) throws InsecurePasswordException ,OwnerAlreadyExistsException{
        LOG.info("attempting to register owner {}",owner.email());

        // Passwort prüfen
        if(!passwordValidator.isPasswordSecure(owner.password())){
            LOG.warn("insecure password für owner {}",owner.email());
            throw new InsecurePasswordException("password entspricht leider nicht die Sicherheit Anforderungen");
        }


        // Prüfen ob der Owner schon existiert
        Owner existing = ownerRepository.find(owner.email());
        if(existing !=null){
            LOG.warn("owner existiert bereit für email {}",owner.email());
            throw new OwnerAlreadyExistsException("Owner mit diese email existiert bereit");
        }

        // Speichern

        ownerRepository.save(owner);
        LOG.info("Erfolgreich Registrierung der Owner {}",owner.email());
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
        LOG.info("Shop '{}' wurde für {} erstellt", shopName, owner.email());
        return owner;
    }

    public boolean login(String username, String password) {
        LOG.debug("Login user {}", username);
        Set<Owner> owners = ownerRepository.findPredicate(
                owner -> owner.email().equals(username) && owner.password().equals(password));

        if (owners.isEmpty()) {
            LOG.info("Login failed for user {}", username);
        } else {
            LOG.info("Login successful for user {}", username);
        }

        return !owners.isEmpty();
    }

    public void updateOwner(String oldEmail, String newEmail, String newName) {
    }
}
