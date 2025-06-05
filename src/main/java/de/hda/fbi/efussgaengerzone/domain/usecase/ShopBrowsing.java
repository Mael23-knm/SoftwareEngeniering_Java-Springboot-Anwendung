package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ShopBrowsing {

    private static final Logger LOG = LoggerFactory.getLogger(ShopBrowsing.class);
    private final ShopRepository shopRepository;

    public ShopBrowsing(ShopRepository shopRepository) {
        this.shopRepository = shopRepository;
    }

    /**
     * Sucht einen Shop basierend auf der E-Mail-Adresse des Besitzers.
     *
     * @param ownerEmail Die E-Mail-Adresse des Shopbesitzers.
     * @return Der gefundene Shop.
     * @throws ShopNotFoundException wenn kein Shop mit diesem Besitzer gefunden wurde.
     */
    public Shop getShopByOwner(String ownerEmail) {
        LOG.info("Looking up shop for owner {}", ownerEmail);
        Set<Shop> shops = shopRepository.findPredicate(shop -> shop.ownerEmail().equals(ownerEmail));
        if (shops.isEmpty()) {
            LOG.info("Shop not found for owner {}", ownerEmail);
            throw new ShopNotFoundException(ownerEmail);
        }
        return shops.stream().findFirst().orElseThrow();
    }

    /**
     * Gibt alle verfügbaren Shops zurück.
     *
     * @return Eine Menge aller Shops.
     */
    public Set<Shop> findAll() {
        LOG.info("Looking up all shops");
        return shopRepository.findPredicate(shop -> true);
    }

    /**
     * Sucht Shops basierend auf eingegebenen Suchwörtern und/oder Tags.
     *
     * @param words Eine Menge von Suchbegriffen, die im Shopnamen oder den Tags vorkommen sollen.
     * @param tags Eine Menge von Tag-Objekten, nach denen gefiltert wird.
     * @return Eine Menge von Shops, die den Suchkriterien entsprechen.
     */
    public Set<Shop> findShopsByQuery(Set<String> words, Set<Tag> tags) {
        LOG.info("Searching shops with words={} and tags={}", words, tags);

        if ((words == null || words.isEmpty()) && (tags == null || tags.isEmpty())) {
            return findAll(); // Keine Filter -> alle Shops zurückgeben
        }

        Set<String> searchWords = words.stream()
                .filter(w -> w != null && !w.isBlank())
                .map(w -> w.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        return shopRepository.findPredicate(shop -> {
            String shopName = shop.name() != null ? shop.name() : "";

            Set<String> tagValues = shop.tags().stream()
                    .map(Tag::value)
                    .collect(Collectors.toSet());

            boolean matchesWords = searchWords.stream().anyMatch(word ->
                    shopName.toLowerCase(Locale.ROOT).contains(word) || tagValues.contains(word)
            );

            boolean matchesTags = tags != null && !tags.isEmpty()
                    && shop.tags().stream().anyMatch(tags::contains);

            return matchesWords || matchesTags;
        });
    }

    /**
     * Sucht einen Shop anhand seiner UUID.
     *
     * @param uuid Die eindeutige ID des Shops.
     * @return Ein Optional, das den Shop enthält, wenn er gefunden wurde.
     */
    public Optional<Shop> findShopById(UUID uuid) {
        LOG.info("Looking up shop for id {}", uuid);
        return shopRepository.findById(uuid);
    }
}
