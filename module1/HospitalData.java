package module1;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class HospitalData {
    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private final Map<Integer, Doctor> doctorsById = Map.of(
            101, doctors.get(0),
            102, doctors.get(1),
            103, doctors.get(2),
            104, doctors.get(3),
            105, doctors.get(4)
    );

    private final Map<Integer, Patient> patientsById = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Anjali"),
            203, new Patient(203, "Vikram"),
            204, new Patient(204, "Sneha"),
            205, new Patient(205, "Rohan")
    );

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public Optional<Doctor> findDoctor(int doctorId) {
        return Optional.ofNullable(doctorsById.get(doctorId));
    }

    public Optional<Patient> findPatient(int patientId) {
        return Optional.ofNullable(patientsById.get(patientId));
    }

    public List<Doctor> findDoctorsBySpecialization(String specialization) {
        String searchText = specialization.strip();
        return doctors.stream()
                .filter(doctor -> doctor.specialization().equalsIgnoreCase(searchText))
                .collect(Collectors.toList());
    }

    public List<Doctor> findDoctorsWithFeeAbove(int minimumFee) {
        Predicate<Doctor> hasHigherFee = doctor -> doctor.fee() > minimumFee;
        return doctors.stream().filter(hasHigherFee).collect(Collectors.toList());
    }

    public List<Doctor> getDoctorsSortedByFee() {
        return doctors.stream()
                .sorted((firstDoctor, secondDoctor) ->
                        Integer.compare(firstDoctor.fee(), secondDoctor.fee()))
                .collect(Collectors.toList());
    }
}
