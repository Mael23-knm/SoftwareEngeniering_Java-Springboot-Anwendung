package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.appointment.Appointment;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentRepository;
import de.hda.fbi.efussgaengerzone.domain.model.reporting.ShopReport;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.VideoMessenger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoField;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class Reporting {
    private static final Logger LOG = LoggerFactory.getLogger(Reporting.class);

    private static final Logger LOG = LoggerFactory.getLogger(Reporting.class);
    private final AppointmentRepository appointmentRepository;

    public Reporting(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
        LOG.info("Reporting-Service initialisiert");
    }

    private static boolean isC(Set<String> c, String cn) {
        return c.contains(cn);
    }

    public ShopReport getShopReport(UUID id) {
        LOG.debug("Erstelle ShopReport für Shop-ID: {}", id);

        Collection<Appointment> appointments = appointmentRepository.findForShopId(id);
        LOG.info("Anzahl Termine für Shop {}: {}", id, appointments.size());

        if (appointments.isEmpty()) {
            LOG.warn("Keine Termine vorhanden für Shop-ID: {}", id);
        }

        List<Appointment> l = new ArrayList<>(appointments);
        long aLW = 0;
        long aCW = 0;
        long aNW = 0;
        long tC = 0;
        Set<String> c = new HashSet<>();
        Map<VideoMessenger, Long> vm = new HashMap<>();

        for (Appointment x : l) {
            LocalDate date = x.dateTime().toLocalDate();

            if (date.isAfter(LocalDate.now().minusDays(7).with(ChronoField.DAY_OF_WEEK, 1).minusDays(1))
                    && date.isBefore(LocalDate.now().with(ChronoField.DAY_OF_WEEK, 1))) {
                aLW++;
            }
            if (date.isBefore(LocalDate.now().plusDays(7).with(ChronoField.DAY_OF_WEEK, 1))
                    && date.isAfter(LocalDate.now().with(ChronoField.DAY_OF_WEEK, 1).minusDays(1))) {
                aCW++;
            }
            if (date.isBefore(LocalDate.now().plusDays(14).with(ChronoField.DAY_OF_WEEK, 1))
                    && date.isAfter(LocalDate.now().plusDays(7).with(ChronoField.DAY_OF_WEEK, 1).minusDays(1))) {
                aNW++;
            }

            if (!isC(c, x.customerName())) {
                tC++;
                c.add(x.customerName());
            }

            VideoMessenger m = x.chosenMessenger();
            vm.put(m, vm.getOrDefault(m, 0L) + 1);
        }

        Map.Entry<VideoMessenger, Long> mpVm = null;
        for (Map.Entry<VideoMessenger, Long> e : vm.entrySet()) {
            if (mpVm == null || e.getValue() >= mpVm.getValue()) {
                mpVm = e;
            }
        }

        LOG.info("Report: letzte Woche: {}, aktuell: {}, nächste Woche: {}, Kunden: {}, Beliebtester Messenger: {}",
                aLW, aCW, aNW, tC, mpVm == null ? "keiner" : mpVm.getKey());

        return new ShopReport(aLW, aCW, aNW, mpVm == null ? Optional.empty() : Optional.of(mpVm.getKey()), tC);
    }
}
