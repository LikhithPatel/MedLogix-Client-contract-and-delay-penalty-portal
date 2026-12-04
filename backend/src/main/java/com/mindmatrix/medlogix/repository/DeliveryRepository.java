package com.mindmatrix.medlogix.repository;

import com.mindmatrix.medlogix.model.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    boolean existsByDeliveryId(String deliveryId);
    List<Delivery> findAllByOrderByScheduledAtDesc();
}
