package com.secogroupe.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.secogroupe.app.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    Page<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(
            String username, String email, Pageable pageable);

    /** Utilisateurs actifs disposant d'une permission donnée (via leurs rôles). */
    @Query("SELECT DISTINCT u FROM User u JOIN u.roles r JOIN r.permissions p "
            + "WHERE p.name = :permission AND u.enabled = true")
    List<User> findByPermission(@Param("permission") String permission);
}
