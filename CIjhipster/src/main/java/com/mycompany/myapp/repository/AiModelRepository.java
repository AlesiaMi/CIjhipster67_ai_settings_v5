package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.AiModel;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the AiModel entity.
 */
@SuppressWarnings("unused")
@Repository
public interface AiModelRepository extends JpaRepository<AiModel, Long>, JpaSpecificationExecutor<AiModel> {
    Optional<AiModel> findFirstByIsActiveTrueOrderByIdAsc();
}

