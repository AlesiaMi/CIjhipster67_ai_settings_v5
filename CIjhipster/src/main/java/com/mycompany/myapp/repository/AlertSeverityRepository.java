package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.AlertSeverity;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AlertSeverity entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AlertSeverityRepository extends JpaRepository<AlertSeverity, Long>, JpaSpecificationExecutor<AlertSeverity> {}
