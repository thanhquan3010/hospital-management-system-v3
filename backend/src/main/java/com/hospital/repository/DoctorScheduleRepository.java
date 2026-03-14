package com.hospital.repository;

import com.hospital.entity.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {
    List<DoctorSchedule> findByDoctorIdAndWorkDateGreaterThanEqualOrderByWorkDateAsc(Long doctorId, LocalDate date);

    Optional<DoctorSchedule> findByDoctorIdAndWorkDate(Long doctorId, LocalDate workDate);
}
