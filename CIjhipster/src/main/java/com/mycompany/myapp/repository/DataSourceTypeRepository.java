package com.mycompany.myapp.repository;

import com.mycompany.myapp.domain.DataSourceType;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the DataSourceType entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DataSourceTypeRepository extends JpaRepository<DataSourceType, Long>, JpaSpecificationExecutor<DataSourceType> {}
