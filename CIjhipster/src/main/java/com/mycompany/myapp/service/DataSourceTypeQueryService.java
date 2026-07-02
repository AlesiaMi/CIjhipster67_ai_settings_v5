package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.DataSourceType;
import com.mycompany.myapp.repository.DataSourceTypeRepository;
import com.mycompany.myapp.service.criteria.DataSourceTypeCriteria;
import com.mycompany.myapp.service.dto.DataSourceTypeDTO;
import com.mycompany.myapp.service.mapper.DataSourceTypeMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link DataSourceType} entities in the database.
 * The main input is a {@link DataSourceTypeCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link DataSourceTypeDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class DataSourceTypeQueryService extends QueryService<DataSourceType> {

    private static final Logger LOG = LoggerFactory.getLogger(DataSourceTypeQueryService.class);

    private final DataSourceTypeRepository dataSourceTypeRepository;

    private final DataSourceTypeMapper dataSourceTypeMapper;

    public DataSourceTypeQueryService(DataSourceTypeRepository dataSourceTypeRepository, DataSourceTypeMapper dataSourceTypeMapper) {
        this.dataSourceTypeRepository = dataSourceTypeRepository;
        this.dataSourceTypeMapper = dataSourceTypeMapper;
    }

    /**
     * Return a {@link List} of {@link DataSourceTypeDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<DataSourceTypeDTO> findByCriteria(DataSourceTypeCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<DataSourceType> specification = createSpecification(criteria);
        return dataSourceTypeMapper.toDto(dataSourceTypeRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(DataSourceTypeCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<DataSourceType> specification = createSpecification(criteria);
        return dataSourceTypeRepository.count(specification);
    }

    /**
     * Function to convert {@link DataSourceTypeCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<DataSourceType> createSpecification(DataSourceTypeCriteria criteria) {
        Specification<DataSourceType> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), DataSourceType_.id),
                    buildStringSpecification(criteria.getCode(), DataSourceType_.code),
                    buildStringSpecification(criteria.getName(), DataSourceType_.name)
                )
            );
        }
        return specification;
    }
}
