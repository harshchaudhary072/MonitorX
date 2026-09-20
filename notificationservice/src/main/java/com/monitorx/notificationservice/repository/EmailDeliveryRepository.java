package com.monitorx.notificationservice.repository;

import com.monitorx.notificationservice.entity.EmailDelivery;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmailDeliveryRepository extends JpaRepository<EmailDelivery, Long> {
    Optional<EmailDelivery> findByEventId(String eventId);
}
