package modules3;

import module2.Appointment;
import module2.AppointmentStatus;
import module2.AppointmentStore;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class HospitalReport {
    private final AppointmentStore appointmentManager;

    public HospitalReport(AppointmentStore appointmentManager) {
        this.appointmentManager = appointmentManager;
    }

    public void printReport() {
        var appointments = appointmentManager.getAppointments();
        long total = appointments.size();
        long booked = appointments.stream()
                .filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                .count();
        long cancelled = total - booked;
        int revenue = calculateRevenue(appointments);
        String highestDoctor = findHighestAppointmentDoctor()
                .orElse("No appointments");

        Map<String, Long> doctorCounts = appointments.stream()
                .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()));

        String report = """
                ==================================================
                HOSPITAL REPORT
                ==================================================
                Total Appointments  : %d
                Booked Appointments : %d
                Cancelled           : %d
                Total Revenue       : Rs.%d
                Highest Doctor      : %s
                Doctor Wise Appointments:
                %s
                Report Generated Successfully!
                """.formatted(total, booked, cancelled, revenue, highestDoctor, formatDoctorCounts(doctorCounts));

        System.out.println(report);
    }

    public void generateAsyncReport() {
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Callable<String> statisticsTask = () -> {
            var appointments = appointmentManager.getAppointments();
            long booked = appointments.stream()
                    .filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                    .count();
            long cancelled = appointments.size() - booked;
            return "Total Appointments : " + appointments.size()
                    + "\nBooked Appointments: " + booked
                    + "\nCancelled          : " + cancelled;
        };

        Callable<Integer> revenueTask = () -> calculateRevenue(appointmentManager.getAppointments());

        try {
            Future<String> statistics = executor.submit(statisticsTask);
            CompletableFuture<String> revenueFuture =
                    CompletableFuture.supplyAsync(() -> {
                        try {
                            int revenue = revenueTask.call();
                            return "Total Revenue      : Rs." + revenue;
                        } catch (Exception exception) {
                            throw new RuntimeException(exception);
                        }
                    }, executor);

            System.out.println("\n========== ASYNC HOSPITAL REPORT ==========");
            System.out.println(statistics.get());
            revenueFuture.thenAccept(System.out::println).join();
            System.out.println("Async report generated successfully!");
        } catch (Exception exception) {
            System.out.println("Report could not be generated: " + exception.getMessage());
        } finally {
            executor.shutdown();
        }
    }

    private int calculateRevenue(java.util.List<Appointment> appointments) {
        return appointments.stream()
                .filter(appointment -> appointment.status() == AppointmentStatus.BOOKED)
                .mapToInt(Appointment::fee)
                .sum();
    }

    private String formatDoctorCounts(Map<String, Long> doctorCounts) {
        if (doctorCounts.isEmpty()) {
            return "No appointments yet.";
        }

        return doctorCounts.entrySet().stream()
                .map(entry -> entry.getKey() + " : " + entry.getValue())
                .collect(Collectors.joining("\n"));
    }

    public Optional<String> findHighestAppointmentDoctor() {
        return appointmentManager.getAppointments().stream()
                .collect(Collectors.groupingBy(Appointment::doctorName, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);
    }
}
