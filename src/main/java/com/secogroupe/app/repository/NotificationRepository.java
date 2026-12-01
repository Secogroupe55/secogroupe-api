package com.secogroupe.app.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.secogroupe.app.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Notifications visibles par l'utilisateur : ciblées sur lui ou globales.
    @Query("SELECT n FROM Notification n WHERE n.recipientUsername = :username OR n.recipientUsername IS NULL")
    Page<Notification> findVisible(@Param("username") String username, Pageable pageable);

    // Notifications visibles et non encore lues par l'utilisateur.
    @Query("SELECT n FROM Notification n WHERE (n.recipientUsername = :username OR n.recipientUsername IS NULL) "
            + "AND :username NOT MEMBER OF n.readBy")
    Page<Notification> findVisibleUnread(@Param("username") String username, Pageable pageable);

    @Query("SELECT COUNT(n) FROM Notification n WHERE (n.recipientUsername = :username OR n.recipientUsername IS NULL) "
            + "AND :username NOT MEMBER OF n.readBy")
    long countUnread(@Param("username") String username);

    @Query("SELECT n FROM Notification n WHERE (n.recipientUsername = :username OR n.recipientUsername IS NULL) "
            + "AND :username NOT MEMBER OF n.readBy")
    List<Notification> findAllVisibleUnread(@Param("username") String username);
}
