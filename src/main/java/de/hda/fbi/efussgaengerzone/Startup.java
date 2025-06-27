package de.hda.fbi.efussgaengerzone;

import de.hda.fbi.efussgaengerzone.domain.model.appointment.Appointment;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentRepository;
import de.hda.fbi.efussgaengerzone.domain.model.owner.Owner;
import de.hda.fbi.efussgaengerzone.domain.model.owner.OwnerRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.OpeningHours;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Shop;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.Tag;
import de.hda.fbi.efussgaengerzone.domain.model.shop.VideoMessenger;
import de.hda.fbi.efussgaengerzone.domain.model.shop.WeeklyOpeningHours;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Component
@Profile("debug")
public class Startup {

    private static final String CUSTOMER_1 = "Wiebke Wodka";
    private static final String CUSTOMER_2 = "Wilhelm Whiskey";
    private static final String CUSTOMER_3 = "Werner Wein";
    private static final String CUSTOMER_4 = "Walter White";
    private static final String CUSTOMER_5 = "Wolfgang Waldmeisterbowle";
    private static final String CUSTOMER_6 = "Mael Kouambeng";
    private static final String CUSTOMER_7 = "Loic Manuel Njepang";


    private final ShopRepository shopRepository;
    private final OwnerRepository ownerRepository;
    private final AppointmentRepository appointmentRepository;

    public Startup(ShopRepository shopRepository, OwnerRepository ownerRepository, AppointmentRepository appointmentRepository) {
        this.shopRepository = shopRepository;
        this.ownerRepository = ownerRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @PostConstruct
    public void init() {
        System.out.println("DEBUG-MODUS: Initialisiere Testdaten...");
        setShopDebugData(createCoffeeShopOwner(), createCigarShopOwner(), createFussballShopOwner());
    }

    private Owner createCoffeeShopOwner() {
        // for testing shop with appointment data
        final var coffeeShopOwner = new Owner(
                "Mr. Coffee",
                "owner@coffee.shop",
                "123"
        );

        ownerRepository.save(coffeeShopOwner);
        return coffeeShopOwner;
    }

    private Owner createCigarShopOwner() {
        // for testing shop without appointments
        final var cigarShopOwner = new Owner(
                "Mr. Tobacco",
                "owner@cigar.shop",
                "123"
        );

        ownerRepository.save(cigarShopOwner);
        return cigarShopOwner;
    }
    private Owner createFussballShopOwner(){
        //um Shop zu testen ohne Termin
        final var FussballShopOwner = new Owner(
                "Mael Kouambeng ",
                "owner@fussball.shop",
                "123"

        );
        ownerRepository.save(FussballShopOwner);
        return FussballShopOwner;
    }

    private void setShopDebugData(Owner coffeeShopOwner, Owner cigarShopOwner, Owner FussballShopOwner) {
        final var nineToFive = new OpeningHours(LocalTime.of(7, 0), LocalTime.of(16, 0));
        final var usualWeeklyOpeningHours = new WeeklyOpeningHours(nineToFive, nineToFive, nineToFive, nineToFive, nineToFive, null);

        final var coffeeShop = new Shop(
                UUID.randomUUID(),
                "Student Coffee Shop",
                "Lust auf einen Original Mensa Kaffee? Dann bist du in unserem Laden genau richtig! Wir, Felix" +
                        " und Dieter, bringen dir die alte Studentenzeit nach Hause und beliefern dich mit Originalen" +
                        " Kaffesorten aus verschiedenen Mensen Deutschlands. Mit dabei haben wir zum Beispiel den leckeren" +
                        "aus Darmstadt, die liebevoll genannte 'Dunkle Plörre' aus Aachen und den starken aus Gießen." +
                        "Bestell bei uns und dir wird bald genauso schlecht wie früher vom Mensa Essen.",
                Set.of(VideoMessenger.WHATSAPP, VideoMessenger.SKYPE),
                usualWeeklyOpeningHours,
                Set.of(Tag.of("coffee"), Tag.of("cheap")),
                true,
                15,
                coffeeShopOwner.email()
        );

        final var cigarShop = new Shop(
                UUID.randomUUID(),
                "Cigar Shop",
                "Zigarren, Zigarillos und die gelegentliche Tabakpfeife für den feinen Herrn von morgen. " +
                        "Wir konzentrieren uns auf Cubanische, Deutsche und Französische Tabakwaren und bieten Ihnen " +
                        "und Ihren Mitbewohnern den klassischen Kneipengeruch aus den 70er Jahren. Bestellen Sie bei uns" +
                        "und Sie erhalten einen Gutschein über 20 EUR für den ersten Lungenvorsorgetermin dazu.",
                Set.of(VideoMessenger.SKYPE, VideoMessenger.ZOOM),
                usualWeeklyOpeningHours,
                Set.of(Tag.of("cigar"), Tag.of("cigarette"), Tag.of("yolo")),
                true,
                10,
                cigarShopOwner.email()
        );

        final var wineShop = new Shop(
                UUID.randomUUID(),
                "Emmas Fine Wine Shop",
                "Emma war der Name meiner Großmutter. Sie war Gastgeberin durch und durch und ihr Name steht " +
                        "für mich für die Atmosphäre, die wir in dieser Weinbar schaffen wollen – ein Gefühl von" +
                        " „Zuhause“. Ein Platz zum Wohlfühlen und Spaß haben. Ein Ort, an dem man sich mit Freunden" +
                        " trifft, gute Unterhaltungen führt und dazu ein Glas Wein und etwas Leckeres genießt. Aber der " +
                        "Name steht noch für mehr, nämlich für ein „Danke“ an meine Familie, ohne die das EMMAS ein" +
                        " Traum geblieben wäre.",
                Set.of(VideoMessenger.ZOOM),
                usualWeeklyOpeningHours,
                Set.of(Tag.of("wine"), Tag.of("deluxe")),
                true,
                15,
                ""
        );

        final var wineAndCoffee = new Shop(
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
                ""
        );
        final var fussballShop = new Shop(
                UUID.randomUUID(),
                "Fussball Shop",
                "Herzlich willkommen beim Fußball Shop! Wir sind spezialisiert auf den Verkauf von " +
                        "hochwertiger Fußballausrüstung. Als Experten in unserem Bereich bieten wir ein umfassendes Sortiment" +
                        "an Fußballartikeln, unterstützt durch ein Team mit mehr als 10 ehemaligen Profispielern." +
                        "Zusätzlich zu unseren Produkten erhalte Sie bei uns fachkundige Beratung aus erster Hand." +
                        "Auf unsere Expertise können Sie vertrauen, denn beim Fußball Shop, ist Fußball mehr als nur ein Sport ",
                Set.of(VideoMessenger.WHATSAPP),
                usualWeeklyOpeningHours,
                Set.of(Tag.of("play"),Tag.of("enjoy")),
                true,
                25,
                FussballShopOwner.email()

        );
        shopRepository.clear();
        Set.of(coffeeShop, cigarShop, wineShop, wineAndCoffee, fussballShop)
                .forEach(shopRepository::save);

        final Collection<Appointment> coffeeShopAppointments = List.of(
                new Appointment(UUID.randomUUID(), CUSTOMER_1, VideoMessenger.SKYPE, "wwod", LocalDateTime.now().minus(7, ChronoUnit.DAYS), Duration.ofMinutes(30)),
                new Appointment(UUID.randomUUID(), CUSTOMER_2, VideoMessenger.ZOOM, "MEETING-1", LocalDateTime.now().minus(2, ChronoUnit.DAYS), Duration.ofMinutes(15)),
                new Appointment(UUID.randomUUID(), CUSTOMER_1, VideoMessenger.SKYPE, "wwod", LocalDateTime.now().plus(4, ChronoUnit.HOURS), Duration.ofMinutes(15)),
                new Appointment(UUID.randomUUID(), CUSTOMER_3, VideoMessenger.ZOOM, "w.wein", LocalDateTime.now().plus(3, ChronoUnit.HOURS), Duration.ofMinutes(15)),
                new Appointment(UUID.randomUUID(), CUSTOMER_4, VideoMessenger.TELEGRAM, "H.Berg", LocalDateTime.now().plus(2, ChronoUnit.DAYS), Duration.ofMinutes(30)),
                new Appointment(UUID.randomUUID(), CUSTOMER_1, VideoMessenger.SKYPE, "wwod", LocalDateTime.now().plus(7, ChronoUnit.DAYS), Duration.ofMinutes(30)),
                new Appointment(UUID.randomUUID(), CUSTOMER_5, VideoMessenger.SKYPE, "wwb", LocalDateTime.now().plus(7, ChronoUnit.DAYS), Duration.ofMinutes(30)),
                new Appointment(UUID.randomUUID(), CUSTOMER_6, VideoMessenger.WHATSAPP,"0123455",LocalDateTime.now().plus(2,ChronoUnit.DAYS), Duration.ofMinutes(45)),
                new Appointment(UUID.randomUUID(), CUSTOMER_7, VideoMessenger.FACETIME,"0156789",LocalDateTime.now().minus(2,ChronoUnit.DAYS), Duration.ofMinutes(37))
        );
        coffeeShopAppointments.forEach(a -> appointmentRepository.save(coffeeShop.id(), a));

    }

}
// Hiert ftüge ich wie angefordert ein Kommentar in die Klasse startup