package com.secogroupe.app.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.secogroupe.app.entity.PreferredVendor;
import com.secogroupe.app.entity.VendorStatus;

public interface PreferredVendorRepository extends JpaRepository<PreferredVendor, Long> {

    @Query("""
            SELECT DISTINCT v FROM PreferredVendor v
            LEFT JOIN v.serviceTypes st
            LEFT JOIN v.states s
            WHERE
            LOWER(v.businessName)  LIKE LOWER(CONCAT('%', :f, '%')) OR
            LOWER(v.contactName)   LIKE LOWER(CONCAT('%', :f, '%')) OR
            LOWER(v.contactEmail)  LIKE LOWER(CONCAT('%', :f, '%')) OR
            LOWER(v.contactPhone)  LIKE LOWER(CONCAT('%', :f, '%')) OR
            LOWER(v.cities)        LIKE LOWER(CONCAT('%', :f, '%')) OR
            LOWER(st)              LIKE LOWER(CONCAT('%', :f, '%')) OR
            LOWER(s)               LIKE LOWER(CONCAT('%', :f, '%'))
            """)
    Page<PreferredVendor> search(@Param("f") String filter, Pageable pageable);

    long countByStatus(VendorStatus status);
}
