package com.creditcard.origination.repository;

import com.creditcard.origination.entity.Application;
import com.creditcard.origination.entity.VirtualCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VirtualCardRepository extends JpaRepository<VirtualCard, Long> {

    boolean existsByCardNumber(String cardNumber);

    Optional<VirtualCard> findByApplication(Application application);

    Optional<VirtualCard> findByApplicationId(Long applicationId);
}
