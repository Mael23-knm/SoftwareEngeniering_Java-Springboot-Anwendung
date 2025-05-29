package de.hda.fbi.efussgaengerzone.adapter;

import de.hda.fbi.efussgaengerzone.domain.model.appointment.Appointment;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentRepository;
import org.springframework.stereotype.Repository;
import de.hda.fbi.efussgaengerzone.domain.model.appointment.AppointmentNotFoundException;


import java.util.*;

@Repository
public class AppointmentRepositoryImpl implements AppointmentRepository {

    private final Map<UUID, List<Appointment>> appointmentsByShop = new HashMap<>();

    @Override
    public Collection<Appointment> findForShopId(UUID shopId) {
        return appointmentsByShop.getOrDefault(shopId, List.of());
    }

    @Override
    public Appointment save(UUID shopId, Appointment newAppointment) {
        appointmentsByShop.computeIfAbsent(shopId, k -> new ArrayList<>()).add(newAppointment);
        return newAppointment;
    }

    @Override
    public Appointment delete(UUID shopId, UUID appointmentId) {
        List<Appointment> shopAppointments = appointmentsByShop.getOrDefault(shopId, List.of());

        Appointment deletedAppointment = null;
        var iterator = shopAppointments.iterator();
        while (iterator.hasNext()) {
            Appointment appointment = iterator.next();
            if (appointmentId.equals(appointment.id())) {
                iterator.remove();
                deletedAppointment = appointment;
            }
        }

        if (deletedAppointment != null) {
            if (shopAppointments.isEmpty()) {
                appointmentsByShop.remove(shopId);
            }
            return deletedAppointment;
        } else {
            throw new AppointmentNotFoundException(
                    String.format("Appointment %s not found for shop %s", appointmentId, shopId));
        }
    }
}
