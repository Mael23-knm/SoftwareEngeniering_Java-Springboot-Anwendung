package de.hda.fbi.efussgaengerzone.domain.usecase;

import de.hda.fbi.efussgaengerzone.domain.model.appointment.Appointment;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentFilter;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentFilterToday;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentRepository;
import de.hda.fbi.efussgaengerzone.domain.model.shop.ShopRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AppointmentScheduling {

    private static final Logger LOG = LoggerFactory.getLogger(AppointmentScheduling.class);

    private final AppointmentRepository appointmentRepository;
    private final ShopRepository shopRepository;

    public AppointmentScheduling(AppointmentRepository appointmentRepository, ShopRepository shopRepository) {
        this.appointmentRepository = appointmentRepository;
        this.shopRepository = shopRepository;
        LOG.info("AppointmentScheduling Service initialisiert");
    }

    public void makeAppointment(UUID shopId, Appointment appointment) {
        LOG.debug("makeAppointment() aufgerufen mit Shop-ID={} und Termin={}", shopId, appointment);
        appointmentRepository.save(shopId, appointment);
    }

    public void deleteAppointment(UUID shopId, UUID appointmentId) {
        LOG.debug("deleteAppointment() aufgerufen mit Shop-ID={} und Termin-ID={}", shopId, appointmentId);
        appointmentRepository.delete(shopId, appointmentId);
    }

    public Optional<Appointment> findNextAppointment(UUID shopId) {
        LOG.debug("findNextAppointment() aufgerufen für Shop-ID={}", shopId);

        Collection<Appointment> allAppointments = appointmentRepository.findForShopId(shopId);

        return allAppointments.stream()
                .filter(AppointmentFilterToday.INSTANCE)
                .min(Comparator.comparing(Appointment::dateTime));
    }

    public Collection<Appointment> searchAppointments(UUID shopId, Set<AppointmentFilter> filters) {
        LOG.debug("searchAppointments() aufgerufen für Shop-ID={} mit Filtern={}", shopId, filters);

        Collection<Appointment> allAppointments = appointmentRepository.findForShopId(shopId);

        if (filters == null || filters.isEmpty()) {
            return allAppointments;
        }

        return allAppointments.stream()
                .filter(appointment -> filters.stream()
                        .allMatch(filter -> filter.test(appointment)))
                .collect(Collectors.toList());
    }

    public List<LocalTime> availableDatesOnDay(UUID shopId, DayOfWeek dayOfWeek) throws ShopNotFoundException {
        LOG.debug("availableDatesOnDay() aufgerufen für Shop-ID={} am {}", shopId, dayOfWeek);

        return List.of();
    }
}
