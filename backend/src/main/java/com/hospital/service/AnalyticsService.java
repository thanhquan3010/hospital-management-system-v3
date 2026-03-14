package com.hospital.service;

import com.hospital.dto.DashboardStatsDTO;
import com.hospital.dto.DepartmentStatsDTO;
import com.hospital.dto.DoctorUtilizationDTO;
import com.hospital.dto.PredictionStatsDTO;
import com.hospital.entity.Appointment;
import com.hospital.entity.Department;
import com.hospital.entity.Doctor;
import com.hospital.entity.Payment;
import com.hospital.enums.AppointmentStatus;
import com.hospital.enums.PaymentStatus;
import com.hospital.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Analytics and Data Aggregation
 */
@Service
@RequiredArgsConstructor
public class AnalyticsService {

        private final AppointmentRepository appointmentRepository;
        private final PatientProfileRepository patientProfileRepository;
        private final DoctorRepository doctorRepository;
        private final DepartmentRepository departmentRepository;
        private final PaymentRepository paymentRepository;

        public DashboardStatsDTO getDashboardStats() {
                List<Appointment> allAppointments = appointmentRepository.findAll();
                List<Payment> allPayments = paymentRepository.findAll();
                LocalDate today = LocalDate.now();

                long todayAppointments = allAppointments.stream()
                                .filter(a -> a.getAppointmentDate().equals(today)).count();

                Map<String, Long> byStatus = allAppointments.stream()
                                .collect(Collectors.groupingBy(a -> a.getStatus().name(), Collectors.counting()));

                Map<String, Long> byDepartment = allAppointments.stream()
                                .collect(Collectors.groupingBy(a -> a.getDepartment().getName(),
                                                Collectors.counting()));

                BigDecimal totalRevenue = allPayments.stream()
                                .filter(p -> p.getStatus() == PaymentStatus.PAID)
                                .map(Payment::getAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal todayRevenue = allPayments.stream()
                                .filter(p -> p.getStatus() == PaymentStatus.PAID && p.getPaidAt() != null
                                                && p.getPaidAt().toLocalDate().equals(today))
                                .map(Payment::getAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                return DashboardStatsDTO.builder()
                                .totalPatients(patientProfileRepository.count())
                                .totalDoctors(doctorRepository.count())
                                .totalAppointments(allAppointments.size())
                                .todayAppointments(todayAppointments)
                                .pendingAppointments(byStatus.getOrDefault("PENDING", 0L))
                                .completedAppointments(byStatus.getOrDefault("COMPLETED", 0L))
                                .cancelledAppointments(byStatus.getOrDefault("CANCELLED", 0L))
                                .totalRevenue(totalRevenue)
                                .todayRevenue(todayRevenue)
                                .appointmentsByStatus(byStatus)
                                .appointmentsByDepartment(byDepartment)
                                .build();
        }

        public List<DoctorUtilizationDTO> getDoctorUtilization() {
                List<Doctor> doctors = doctorRepository.findAll();
                List<Appointment> allAppointments = appointmentRepository.findAll();
                List<Payment> allPayments = paymentRepository.findAll();

                return doctors.stream().map(doctor -> {
                        List<Appointment> doctorAppts = allAppointments.stream()
                                        .filter(a -> a.getDoctor().getId().equals(doctor.getId()))
                                        .collect(Collectors.toList());

                        long completed = doctorAppts.stream()
                                        .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();
                        long cancelled = doctorAppts.stream()
                                        .filter(a -> a.getStatus() == AppointmentStatus.CANCELLED).count();
                        long noShow = doctorAppts.stream()
                                        .filter(a -> a.getStatus() == AppointmentStatus.NO_SHOW).count();

                        double utilization = doctorAppts.isEmpty() ? 0 : (double) completed / doctorAppts.size() * 100;

                        BigDecimal revenue = allPayments.stream()
                                        .filter(p -> p.getStatus() == PaymentStatus.PAID
                                                        && p.getAppointment().getDoctor().getId()
                                                                        .equals(doctor.getId()))
                                        .map(Payment::getAmount)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        return DoctorUtilizationDTO.builder()
                                        .doctorId(doctor.getId())
                                        .doctorName(doctor.getFullName())
                                        .departmentName(doctor.getDepartment().getName())
                                        .totalAppointments(doctorAppts.size())
                                        .completedAppointments(completed)
                                        .cancelledAppointments(cancelled)
                                        .noShowAppointments(noShow)
                                        .utilizationRate(utilization)
                                        .revenue(revenue)
                                        .build();
                }).collect(Collectors.toList());
        }

        public List<DepartmentStatsDTO> getDepartmentStats() {
                List<Department> departments = departmentRepository.findAll();
                List<Appointment> allAppointments = appointmentRepository.findAll();
                List<Doctor> allDoctors = doctorRepository.findAll();
                List<Payment> allPayments = paymentRepository.findAll();

                return departments.stream().map(dept -> {
                        long deptDoctors = allDoctors.stream()
                                        .filter(d -> d.getDepartment().getId().equals(dept.getId())).count();

                        List<Appointment> deptAppts = allAppointments.stream()
                                        .filter(a -> a.getDepartment().getId().equals(dept.getId()))
                                        .collect(Collectors.toList());

                        long completed = deptAppts.stream()
                                        .filter(a -> a.getStatus() == AppointmentStatus.COMPLETED).count();

                        BigDecimal revenue = allPayments.stream()
                                        .filter(p -> p.getStatus() == PaymentStatus.PAID
                                                        && p.getAppointment().getDepartment().getId()
                                                                        .equals(dept.getId()))
                                        .map(Payment::getAmount)
                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                        return DepartmentStatsDTO.builder()
                                        .departmentId(dept.getId())
                                        .departmentName(dept.getName())
                                        .totalDoctors(deptDoctors)
                                        .totalAppointments(deptAppts.size())
                                        .completedAppointments(completed)
                                        .revenue(revenue)
                                        .build();
                }).collect(Collectors.toList());
        }

        /**
         * Honest Name: Moving Average Volume Estimator
         * Note: Uses simple 4-week moving average for "predictions", not machine
         * learning.
         */
        public PredictionStatsDTO getPredictions() {
                LocalDate today = LocalDate.now();
                LocalDate fourWeeksAgo = today.minusWeeks(4);

                List<Appointment> recentAppointments = appointmentRepository.findAll().stream()
                                .filter(a -> a.getAppointmentDate() != null &&
                                                a.getAppointmentDate().isAfter(fourWeeksAgo) &&
                                                a.getAppointmentDate().isBefore(today.plusDays(1)))
                                .collect(Collectors.toList());

                long totalLast4Weeks = recentAppointments.size();
                long avgPerWeek = totalLast4Weeks / 4;

                LocalDate oneWeekAgo = today.minusWeeks(1);
                long lastWeekVolume = recentAppointments.stream()
                                .filter(a -> a.getAppointmentDate().isAfter(oneWeekAgo))
                                .count();

                double trend = lastWeekVolume > 0 ? ((double) (avgPerWeek - lastWeekVolume) / lastWeekVolume) * 100 : 0;

                Map<String, Long> byDept = recentAppointments.stream()
                                .collect(Collectors.groupingBy(a -> a.getDepartment().getName(),
                                                Collectors.collectingAndThen(Collectors.counting(),
                                                                count -> count / 4)));

                return PredictionStatsDTO.builder()
                                .predictedPatientVolumeNextWeek(avgPerWeek)
                                .actualPatientVolumeLastWeek(lastWeekVolume)
                                .growthTrendPercentage(trend)
                                .predictedVolumeByDepartment(byDept)
                                .build();
        }
}
