package com.tutoring.scheduling.service;

import com.tutoring.scheduling.model.Appointment;
import com.tutoring.scheduling.model.AvailabilitySlot;
import com.tutoring.scheduling.model.AvailabilitySlotView;
import com.tutoring.scheduling.repository.AppointmentRepository;
import com.tutoring.scheduling.repository.AvailabilitySlotRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final AvailabilitySlotRepository slotRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              AvailabilitySlotRepository slotRepository) {
        this.appointmentRepository = appointmentRepository;
        this.slotRepository = slotRepository;
    }

    public List<AvailabilitySlotView> getAvailableSlots() {
        return appointmentRepository.findAvailableSlotsWithTutor();
    }

    /**
     * Books an appointment under a SERIALIZABLE transaction. The conditional
     * UPDATE in markBooked() is the primary guard against double-booking — if
     * it returns 0, another transaction already claimed the slot.
     *
     * The notification call is intentionally NOT made here. It happens in the
     * controller after this method returns so that a remote service failure
     * cannot roll back a successful booking.
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Long bookAppointment(Long slotId, Long studentId, String notes) {
        AvailabilitySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found: " + slotId));

        int updated = slotRepository.markBooked(slotId);
        if (updated == 0) {
            throw new IllegalStateException("Slot " + slotId + " is no longer available.");
        }

        Appointment a = new Appointment();
        a.setSlotId(slotId);
        a.setStudentId(studentId);
        a.setTutorId(slot.getTutorId());
        a.setNotes(notes);

        Long appointmentId = appointmentRepository.insert(a);
        log.info("Appointment {} booked: student={} tutor={} slot={}",
                appointmentId, studentId, slot.getTutorId(), slotId);

        return appointmentId;
    }

    public Optional<Appointment> findAppointment(Long id) {
        return appointmentRepository.findById(id);
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found: " + id));
        appointmentRepository.cancel(id);
        slotRepository.markAvailable(appointment.getSlotId());
        log.info("Appointment {} cancelled, slot {} released", id, appointment.getSlotId());
    }
}
