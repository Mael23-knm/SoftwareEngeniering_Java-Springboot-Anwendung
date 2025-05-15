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

    public Shop getShopByOwner(String ownerEmail) {
        LOG.info("Looking up shop for owner {}", ownerEmail);
        Set<Shop> shops = shopRepository.findPredicate(shop -> shop.ownerEmail().equals(ownerEmail));
        if (shops.isEmpty()) {
            LOG.info("Shop not found for owner {}", ownerEmail);
            throw new ShopNotFoundException(ownerEmail);
        }
        return shops.stream().findFirst().orElseThrow();
    }

   /* public Set<Shop> findAll() {
        return Set.of();
    }*/
   public Set<Shop> findAll() {
       LOG.info("Looking up all shops");
       return shopRepository.findPredicate(shop -> true);
   }

    /*public Set<Shop> findShopsByQuery(Set<String> words, Set<Tag> tags) {
        return Set.of();
    }*/
    public Set<Shop> findShopsByQuery(Set<String> words, Set<Tag> tags) {

        LOG.info("Searching shops with words={} and tags={}", words, tags);

        if ((words == null || words.isEmpty()) && (tags == null || tags.isEmpty())) {
            return findAll(); // Keine Filter -> alle Shops zurückgeben
        }

        // Wandle Suchwörter in lowercase um (da tags lowercase sind und wir Case-insensitive suchen wollen)
        Set<String> searchWords = words.stream()
                .filter(w -> w != null && !w.isBlank())
                .map(w -> w.toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet());

        return shopRepository.findPredicate(shop -> {
            String shopName;
            if (shop.name() != null) {
                shopName = shop.name();
            } else {
                shopName = "";
            }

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

    public Optional<Shop> findShopById(UUID uuid) {
        LOG.info("Looking up shop for id {}", uuid);
        return shopRepository.findById(uuid);
    }



}
