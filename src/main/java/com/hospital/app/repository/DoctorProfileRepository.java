package com.hospital.app.repository;

import com.hospital.app.entity.DoctorProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorProfileRepository extends JpaRepository<DoctorProfile, UUID> {
    Optional<DoctorProfile> findByUser_Id(UUID userId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select profile from DoctorProfile profile where profile.id = :id")
    Optional<DoctorProfile> findByIdForUpdate(@Param("id") UUID id);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select profile from DoctorProfile profile where profile.user.id = :userId")
    Optional<DoctorProfile> findByUserIdForUpdate(@Param("userId") UUID userId);
    boolean existsByLicenseNumber(String licenseNumber);
    List<DoctorProfile> findByAcceptingAppointmentsTrue();
}