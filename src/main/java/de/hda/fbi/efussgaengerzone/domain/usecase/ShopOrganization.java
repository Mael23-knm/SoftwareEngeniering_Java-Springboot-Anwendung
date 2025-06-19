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
        LOG.debug("ShopOrganization created with ShopRepository {}", shopRepository);
    }

    public void createShop(Shop shop) {
        LOG.info("Create shop {}", shop);
        shopRepository.save(shop);
    }

    public void updateShopEmail(UUID shopId, String newMail) {
    }

    public void changeShop(Shop shop) {
        Optional<Shop> existingShop = shopRepository.findById(shop.id());

        if (existingShop.isEmpty()) {
            LOG.warn("Shop with id {} does not exist", shop.id());
            throw new ShopNotFoundException(shop.id());
        }

        LOG.info("Changed shop {}", shop);
        // save creates the shop or updates an existing one
        shopRepository.save(shop);
    }

}

