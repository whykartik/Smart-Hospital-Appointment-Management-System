package module2;

public sealed interface AppointmentItem permits Appointment {
    int id();
    String doctorName();
    AppointmentStatus status();
}
