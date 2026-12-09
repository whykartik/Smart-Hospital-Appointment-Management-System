package module2;

import module1.HospitalData;
import module1.Doctor;
import module1.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppointmentStore {
    private final HospitalData hospitalData;
    private final List<Appointment> appointments = new ArrayList<>();
    private int nextAppointmentId = 5001;

    public AppointmentStore(HospitalData hospitalData) {
        this.hospitalData = hospitalData;
    }

    public Optional<Appointment> book(int patientId, int doctorId, LocalDate date, LocalTime time) {
        Optional<Patient> patient = hospitalData.findPatient(patientId);
        Optional<Doctor> doctor = hospitalData.findDoctor(doctorId);

        if (patient.isEmpty() || doctor.isEmpty()) {
            return Optional.empty();
        }

        boolean duplicate = appointments.stream()
                .anyMatch(appointment ->
                        appointment.status() == AppointmentStatus.BOOKED
                                && appointment.doctorName().equals(doctor.get().name())
                                && appointment.date().equals(date)
                                && appointment.time().equals(time));

        if (duplicate) {
            throw new IllegalStateException("This doctor already has an appointment at that date and time.");
        }

        Appointment appointment = new Appointment(
                nextAppointmentId++,
                patient.get().name(),
                doctor.get().name(),
                date,
                time,
                doctor.get().fee(),
                AppointmentStatus.BOOKED
        );
        appointments.add(appointment);
        return Optional.of(appointment);
    }

    public Optional<Appointment> findById(int appointmentId) {
        return appointments.stream()
                .filter(appointment -> appointment.id() == appointmentId)
                .findFirst();
    }

    public boolean cancel(int appointmentId) {
        Optional<Appointment> found = findById(appointmentId);
        if (found.isEmpty() || found.get().status() == AppointmentStatus.CANCELLED) {
            return false;
        }

        int index = appointments.indexOf(found.get());
        Appointment oldAppointment = found.get();
        appointments.set(index, new Appointment(
                oldAppointment.id(),
                oldAppointment.patientName(),
                oldAppointment.doctorName(),
                oldAppointment.date(),
                oldAppointment.time(),
                oldAppointment.fee(),
                AppointmentStatus.CANCELLED
        ));
        return true;
    }

    public List<Appointment> getAppointments() {
        return List.copyOf(appointments);
    }

    public List<Appointment> getAppointmentsForToday() {
        LocalDate today = LocalDate.now();
        return appointments.stream()
                .filter(appointment -> appointment.date().equals(today))
                .filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                .toList();
    }
}
