import module1.HospitalData;
import module1.Doctor;
import module1.Patient;
import module2.Appointment;
import module2.AppointmentItem;
import module2.AppointmentStore;
import modules3.HospitalReport;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.function.Consumer;

public class Main {
    static Scanner input = new Scanner(System.in);
    static HospitalData hospitalData = new HospitalData();
    static AppointmentStore appointmentManager = new AppointmentStore(hospitalData);
    static HospitalReport hospitalReport = new HospitalReport(appointmentManager);

    public static void main(String[] args) {
        int choice;

        do {
            showMenu();
            choice = readNumber("Choose an option (1-11): ");

            switch (choice) {
                case 1 -> showDoctors();
                case 2 -> findDoctors();
                case 3 -> findPatient();
                case 4 -> bookAppointment();
                case 5 -> showAppointments();
                case 6 -> findAppointment();
                case 7 -> cancelAppointment();
                case 8 -> showTodayAppointments();
                case 9 -> hospitalReport.printReport();
                case 10 -> hospitalReport.generateAsyncReport();
                case 11 -> System.out.println("\nThank you for using Smart Hospital. Take care!");
                default -> System.out.println("\nThat option is not available. Please choose from 1 to 11.");
            }
        } while (choice != 11);

        input.close();
    }

    static void showMenu() {
        System.out.print("""
                ==================================================
                  SMART HOSPITAL
                  Appointment Management
                ==================================================
                  1. View all doctors
                  2. Find a doctor by specialization
                  3. Look up a patient
                  4. Book an appointment
                  5. View all appointments
                  6. Find an appointment
                  7. Cancel an appointment
                  8. View today's appointments
                  9. Generate a hospital report
                 10. Generate an async report
                 11. Exit

                ==================================================

                """);
    }

    static void showDoctors() {
        Consumer<Doctor> displayDoctor = doctor -> System.out.printf(
                "%-7d %-18s %-16s Rs.%-8d%n",
                doctor.id(), doctor.name(), doctor.specialization(), doctor.fee());

        System.out.println("\nAVAILABLE DOCTORS");
        printDoctorHeader();
        hospitalData.getDoctors().forEach(displayDoctor);

        System.out.println("\nDOCTORS WITH A CONSULTATION FEE ABOVE RS.600");
        printDoctorHeader();
        hospitalData.findDoctorsWithFeeAbove(600).forEach(displayDoctor);

        System.out.println("\nDOCTORS ORDERED BY CONSULTATION FEE");
        printDoctorHeader();
        hospitalData.getDoctorsSortedByFee().forEach(displayDoctor);
    }

    static void printDoctorHeader() {
        System.out.printf("%-7s %-18s %-16s %-10s%n",
                "ID", "Doctor", "Specialization", "Fee");
        System.out.println("-------------------------------------------------------------");
    }

    static void findDoctors() {
        System.out.print("Enter a specialization (for example, Dentist): ");
        String specialization = input.nextLine().strip();
        List<Doctor> doctors = hospitalData.findDoctorsBySpecialization(specialization);

        if (doctors.isEmpty()) {
            System.out.println("\nWe couldn't find a doctor in " + specialization + ".");
        } else {
            System.out.println("\nMATCHING DOCTORS");
            printDoctorHeader();
            for (Doctor doctor : doctors) {
                System.out.printf("%-7d %-18s %-16s Rs.%-8d%n",
                        doctor.id(), doctor.name(), doctor.specialization(), doctor.fee());
            }
        }
    }

    static void findPatient() {
        int patientId = readNumber("Enter the patient ID: ");
        Optional<Patient> patient = hospitalData.findPatient(patientId);

        if (patient.isPresent()) {
            Patient foundPatient = patient.get();
            System.out.println("\nPATIENT DETAILS");
            System.out.println("Patient ID   : " + foundPatient.id());
            System.out.println("Patient Name : " + foundPatient.name());
        } else {
            System.out.println("\nWe couldn't find a patient with ID " + patientId + ".");
        }
    }

    static void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");

        int patientId = readNumber("Enter the patient ID: ");
        int doctorId = readNumber("Enter the doctor ID: ");

        if (hospitalData.findPatient(patientId).isEmpty()) {
            System.out.println("\nThat patient ID does not exist. Please check it and try again.");
            return;
        }

        if (hospitalData.findDoctor(doctorId).isEmpty()) {
            System.out.println("\nThat doctor ID does not exist. Please check it and try again.");
            return;
        }

        LocalDate date = readDate();
        LocalTime time = readTime();

        if (date == null || time == null) {
            return;
        }

        if (date.equals(LocalDate.now()) && time.isBefore(LocalTime.now())) {
            System.out.println("The appointment time cannot be in the past.");
            return;
        }

        try {
            Optional<Appointment> booking =
                    appointmentManager.book(patientId, doctorId, date, time);

            if (booking.isPresent()) {
                System.out.println("\n========== CONFIRMATION ==========");
                printAppointment(booking.get());
                System.out.println("Appointment booked successfully.");
            }
        } catch (IllegalStateException exception) {
            System.out.println(exception.getMessage());
        }
    }

    static void showAppointments() {
        var appointments = appointmentManager.getAppointments();

        if (appointments.isEmpty()) {
            System.out.println("\nNo appointments have been booked yet.");
        } else {
            for (Appointment appointment : appointments) {
                printAppointment(appointment);
                System.out.println("--------------------------------");
            }
        }
    }

    static void findAppointment() {
        int appointmentId = readNumber("Enter the appointment ID: ");
        Optional<Appointment> searchResult = appointmentManager.findById(appointmentId);

        if (searchResult.isPresent()) {
            printAppointment(searchResult.get());
        } else {
            System.out.println("\nWe couldn't find an appointment with ID " + appointmentId + ".");
        }
    }

    static void cancelAppointment() {
        int appointmentId = readNumber("Enter the appointment ID: ");

        if (appointmentManager.cancel(appointmentId)) {
            System.out.println("\nAppointment " + appointmentId + " was cancelled successfully.");
        } else {
            System.out.println("\nThis appointment could not be cancelled. It may not exist or may already be cancelled.");
        }
    }

    static void showTodayAppointments() {
        var appointments = appointmentManager.getAppointmentsForToday();

        if (appointments.isEmpty()) {
            System.out.println("\nThere are no appointments scheduled for today.");
        } else {
            for (Appointment appointment : appointments) {
                printAppointment(appointment);
            }
        }
    }

    static void printAppointment(AppointmentItem item) {
        switch (item) {
            case Appointment appointment -> {
                System.out.println("Appointment ID  : " + appointment.id());
                System.out.println("Patient Name    : " + appointment.patientName());
                System.out.println("Doctor Name     : " + appointment.doctorName());
                System.out.println("Appointment Date: " +
                        appointment.date().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                System.out.println("Time            : " +
                        appointment.time().format(DateTimeFormatter.ofPattern("hh:mm a")));
                System.out.println("Consultation Fee: Rs." + appointment.fee());
                System.out.println("Status          : " + appointment.status());
            }
        }
    }

    static int readNumber(String message) {
        while (true) {
            System.out.print(message);
            String enteredText = input.nextLine().strip();

            try {
                return Integer.parseInt(enteredText);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a number, such as 101.");
            }
        }
    }

    static LocalDate readDate() {
        System.out.print("Enter the appointment date (yyyy-MM-dd): ");
        String enteredDate = input.nextLine().strip();

        try {
            LocalDate date = LocalDate.parse(enteredDate);
            if (date.isBefore(LocalDate.now())) {
                System.out.println("The appointment date cannot be in the past.");
                return null;
            }
            return date;
        } catch (DateTimeParseException exception) {
            System.out.println("Please use a valid date in yyyy-MM-dd format.");
            return null;
        }
    }

    static LocalTime readTime() {
        System.out.print("Enter the appointment time (24-hour HH:mm): ");
        String enteredTime = input.nextLine().strip();

        try {
            return LocalTime.parse(enteredTime);
        } catch (DateTimeParseException exception) {
            System.out.println("Please use a valid time in HH:mm format.");
            return null;
        }
    }
}
