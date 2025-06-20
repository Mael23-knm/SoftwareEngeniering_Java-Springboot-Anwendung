package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.shop.OpeningHours;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Tag;
import de.hda.fbi.efussgaengerzone.domain.model.shop.VideoMessenger;
import de.hda.fbi.efussgaengerzone.domain.model.shop.WeeklyOpeningHours;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
/*class ShopBrowsingTest {

    @Mock
    private ShopRepository repository;

    @InjectMocks
    private ShopBrowsing shopBrowsing;

    final OpeningHours nineToFive = new OpeningHours(LocalTime.of(7, 0), LocalTime.of(16, 0));
    final WeeklyOpeningHours usualWeeklyOpeningHours = new WeeklyOpeningHours(nineToFive, nineToFive, nineToFive, nineToFive, nineToFive, null);

    final private Shop wineAndCoffee = new Shop(
            UUID.randomUUID(),
            "Wine and Coffee Shop",
            "Unser Name ist Programm. Wir bieten Ihnen Weine von kleinen, aber ausgezeichneten Wein-" +
                    " gütern, von welchen wir unsere Ware direkt beziehen. Der Umweg über den Zwischenhandel " +
                    "entfällt, so dass Spitzenweine zu einem günstigen Preis angeboten werden können.",
            Set.of(VideoMessenger.ZOOM),
            usualWeeklyOpeningHours,
            Set.of(Tag.of("deluxe"), Tag.of("yolo")),
            true,
            10,
            "test@owner.de"
    );

    final private Shop fussballClub = new Shop(
            UUID.randomUUID(),
            "Fussball Club",
            "Lorem ipsum",
            Set.of(VideoMessenger.ZOOM),
            usualWeeklyOpeningHours,
            Set.of(Tag.of("deluxe"), Tag.of("fussball")),
            true,
            10,
            "test2@owner.de"
    );

    final private Shop PSG = new Shop(
            UUID.randomUUID(),
            "PSG",
            "Lorem ipsum",
            Set.of(VideoMessenger.ZOOM),
            usualWeeklyOpeningHours,
            Set.of(Tag.of("deluxe"), Tag.of("paris")),
            true,
            10,
            "test3@owner.de"
    );


    @Test
    void findAll() {
        Set<Shop> shops = Set.of(wineAndCoffee,  fussballClub, PSG);
        given(repository.findAll()).willReturn(shops);

        var result = shopBrowsing.findAll();
        assertThat(result).isEqualTo(shops);
        verify(repository).findAll();
    }

    @Test
    void findShopsByQuery() {
    }

    @Test
    void findShopById() {
    }


    // im Ausgangsprojekt belassen
    @Nested
    class GetShopByOwner {
        @Test
        void whenShopExistsForOwnerEmailThenReturnIt() {
            // given
            given(repository.findPredicate(any())).willReturn(Set.of(wineAndCoffee));

            // when
            var shop = shopBrowsing.getShopByOwner(wineAndCoffee.ownerEmail());

            // then
            assertThat(shop).isEqualTo(wineAndCoffee);
        }

        @Test
        void whenShopDoesNotExistThrowError() {
            // given
            given(repository.findPredicate(any())).willReturn(emptySet());

            // when
            assertThatThrownBy(() -> shopBrowsing.getShopByOwner("unknown-email"))
                    .isInstanceOf(ShopNotFoundException.class);
        }
    }

}*/
class ShopBrowsingTest {

    @Mock
    private ShopRepository repository;

    @InjectMocks
    private ShopBrowsing shopBrowsing;

    final OpeningHours nineToFive = new OpeningHours(LocalTime.of(7, 0), LocalTime.of(16, 0));
    final WeeklyOpeningHours usualWeeklyOpeningHours = new WeeklyOpeningHours(nineToFive, nineToFive, nineToFive, nineToFive, nineToFive, null);

    final private Shop wineAndCoffee = new Shop(
            UUID.randomUUID(),
            "Wine and Coffee Shop",
            "Unser Name ist Programm. [...]",
            Set.of(VideoMessenger.ZOOM),
            usualWeeklyOpeningHours,
            Set.of(Tag.of("deluxe"), Tag.of("yolo")),
            true,
            10,
            "test@owner.de"
    );

    @Nested
    class GetShopByOwner {
        @Test
        void whenShopExistsForOwnerEmailThenReturnIt() {
            given(repository.findPredicate(any())).willReturn(Set.of(wineAndCoffee));
            var shop = shopBrowsing.getShopByOwner(wineAndCoffee.ownerEmail());
            assertThat(shop).isEqualTo(wineAndCoffee);
        }

        @Test
        void whenShopDoesNotExistThrowError() {
            given(repository.findPredicate(any())).willReturn(emptySet());
            assertThatThrownBy(() -> shopBrowsing.getShopByOwner("unknown-email"))
                    .isInstanceOf(ShopNotFoundException.class);
        }
    }

    @Nested
    class FindAll {
        @Test
        void returnsAllShops() {
            given(repository.findAll()).willReturn(Set.of(wineAndCoffee));
            var result = shopBrowsing.findAll();
            assertThat(result).containsExactly(wineAndCoffee);
        }
    }

    @Nested
    class FindShopById {
        @Test
        void whenShopExistsThenReturnOptionalWithShop() {
            given(repository.findById(wineAndCoffee.id())).willReturn(Optional.of(wineAndCoffee));
            var result = shopBrowsing.findShopById(wineAndCoffee.id());
            assertThat(result).contains(wineAndCoffee);
        }

        @Test
        void whenShopNotFoundThenReturnEmptyOptional() {
            UUID unknownId = UUID.randomUUID();
            given(repository.findById(unknownId)).willReturn(Optional.empty());
            var result = shopBrowsing.findShopById(unknownId);
            assertThat(result).isEmpty();
        }
    }

    @Nested
    class FindShopsByQuery {
        @Test
        void returnsShopsMatchingWordsOrTags() {
            Set<String> words = Set.of("wine");
            Set<Tag> tags = Set.of(Tag.of("yolo"));
            given(repository.findPredicate(any())).willReturn(Set.of(wineAndCoffee));

            var result = shopBrowsing.findShopsByQuery(words, tags);
            assertThat(result).contains(wineAndCoffee);
        }

        @Test
        void throwsExceptionWhenWordsAndTagsEmpty() {
            assertThatThrownBy(() -> shopBrowsing.findShopsByQuery(emptySet(), emptySet()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("no words or tags");
        }
    }
}