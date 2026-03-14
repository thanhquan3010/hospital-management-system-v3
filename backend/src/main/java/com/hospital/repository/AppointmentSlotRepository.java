package com.hospital.repository;

import com.hospital.entity.AppointmentSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AppointmentSlotRepository extends JpaRepository<AppointmentSlot, Long> {
    List<AppointmentSlot> findByDoctorScheduleDoctorIdAndDoctorScheduleWorkDate(Long doctorId, LocalDate date);

    List<AppointmentSlot> findByDoctorScheduleId(Long scheduleId);
}
