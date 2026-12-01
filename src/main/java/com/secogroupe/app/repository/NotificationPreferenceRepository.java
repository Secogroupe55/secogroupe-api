package com.secogroupe.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.secogroupe.app.entity.NotificationPreference;
import com.secogroupe.app.entity.User;

public interface NotificationPreferenceRepository extends JpaRepository<NotificationPreference, Long> {

    Optional<NotificationPreference> findByUserAndEventType(User user, String eventType);

    List<NotificationPreference> findByUser(User user);
}
