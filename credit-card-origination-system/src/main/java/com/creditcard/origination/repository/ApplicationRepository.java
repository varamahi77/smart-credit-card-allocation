package com.creditcard.origination.repository;

import com.creditcard.origination.entity.Application;
import com.creditcard.origination.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByNationalIdAndStatus(String nationalId, ApplicationStatus status);

    Optional<Application> findByNationalId(String nationalId);
}
