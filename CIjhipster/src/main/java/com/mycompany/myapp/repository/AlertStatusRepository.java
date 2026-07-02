package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.AlertStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AlertStatus entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AlertStatusRepository extends JpaRepository<AlertStatus, Long>, JpaSpecificationExecutor<AlertStatus> {}
