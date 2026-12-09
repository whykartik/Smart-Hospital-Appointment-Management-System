package module2;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int id,
        String patientName,
        String doctorName,
        LocalDate date,
        LocalTime time,
        int fee,
        AppointmentStatus status
) implements AppointmentItem {
}
