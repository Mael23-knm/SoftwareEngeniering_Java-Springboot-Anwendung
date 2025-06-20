package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static java.util.stream.Collectors.toSet;

@Service
public class ShopBrowsing {

    private static final Logger LOG = LoggerFactory.getLogger(ShopBrowsing.class);
    private final ShopRepository shopRepository;

    public ShopBrowsing(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
        LOG.info("ShopBrowsing Service initialisiert");
    }

    public Shop getShopByOwner(String ownerEmail) {
        LOG.debug("getShopByOwner() aufgerufen mit E-Mail: {}", ownerEmail);
        Set<Shop> shops = shopRepository.findPredicate(shop -> shop.ownerEmail().equals(ownerEmail));
        if (shops.isEmpty()) {
            LOG.warn("Kein Shop gefunden für Owner-E-Mail: {}", ownerEmail);
            throw new ShopNotFoundException(ownerEmail);
        }
        Shop result = shops.iterator().next();
        LOG.info("Shop gefunden für Owner: {}", result);
        return result;
    }

    public Set<Shop> findAll() {
        LOG.debug("findAll() – Alle Shops werden abgefragt");
        Set<Shop> result = shopRepository.findAll();
        LOG.info("Anzahl gefundener Shops: {}", result.size());
        return result;
    }

    public Set<Shop> findShopsByQuery(Set<String> words, Set<Tag> tags) {
        LOG.debug("findShopsByQuery() aufgerufen mit Worten: {} und Tags: {}", words, tags);

        if (words.isEmpty() && tags.isEmpty()) {
            LOG.error("Fehlgeschlagene Suche: weder Worte noch Tags übergeben");
            throw new IllegalArgumentException("no words or tags provided for shop search");
        }

        var wordsLower = words.stream()
                .map(String::toLowerCase)
                .collect(toSet());

        Set<Shop> result = shopRepository.findPredicate(
                shop -> shopNameContainsWord(shop, wordsLower) || shopHasTags(shop, tags)
        );

        LOG.info("Shops gefunden mit gegebener Query: {}", result.size());
        return result;
    }

    public Optional<Shop> findShopById(UUID uuid) {
        LOG.debug("findShopById() aufgerufen mit UUID: {}", uuid);
        Optional<Shop> shop = shopRepository.findById(uuid);
        if (shop.isPresent()) {
            LOG.info("Shop gefunden für UUID {}", uuid);
        } else {
            LOG.warn("Kein Shop gefunden für UUID {}", uuid);
        }
        return shop;
    }

    private boolean shopNameContainsWord(Shop shop, Set<String> words) {
        return words.stream()
                .anyMatch(word -> shop.name().toLowerCase().contains(word));
    }

    private boolean shopHasTags(Shop shop, Set<Tag> tags) {
        return tags.stream()
                .anyMatch(tag -> shop.tags().contains(tag));
    }
}
