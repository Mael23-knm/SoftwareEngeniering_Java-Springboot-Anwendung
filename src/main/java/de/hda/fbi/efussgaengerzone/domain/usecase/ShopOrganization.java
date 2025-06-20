package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class ShopOrganization {

    private static final Logger LOG = org.slf4j.LoggerFactory.getLogger(ShopOrganization.class);

    final ShopRepository shopRepository;

    public ShopOrganization(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
        LOG.info("ShopOrganization Service initialisiert");
    }

    public void createShop(Shop shop) {
        LOG.debug("createShop() aufgerufen mit: {}", shop);
        shopRepository.save(shop);
        LOG.info("Shop erstellt: {}", shop);
    }

    public void updateShopEmail(UUID shopId, String newMail) {
    }

    public void changeShop(Shop shop) {
        LOG.debug("changeShop() aufgerufen für Shop-ID={}", shop.id());
        Optional<Shop> existingShop = shopRepository.findById(shop.id());

        if (existingShop.isEmpty()) {
            LOG.error("Shop-ID={} nicht gefunden – Abbruch", shop.id());
            throw new ShopNotFoundException(shop.id());
        }

        shopRepository.save(shop);
        LOG.info("Shop geändert: {}", shop);
    }

}

