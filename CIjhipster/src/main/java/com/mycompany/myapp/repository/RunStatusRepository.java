package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.RunStatus;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the RunStatus entity.
 */
@SuppressWarnings("unused")
@Repository
public interface RunStatusRepository extends JpaRepository<RunStatus, Long>, JpaSpecificationExecutor<RunStatus> {}
