package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.RunStatus;
import com.mycompany.myapp.repository.RunStatusRepository;
import com.mycompany.myapp.service.criteria.RunStatusCriteria;
import com.mycompany.myapp.service.dto.RunStatusDTO;
import com.mycompany.myapp.service.mapper.RunStatusMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link RunStatus} entities in the database.
 * The main input is a {@link RunStatusCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link RunStatusDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class RunStatusQueryService extends QueryService<RunStatus> {

    private static final Logger LOG = LoggerFactory.getLogger(RunStatusQueryService.class);

    private final RunStatusRepository runStatusRepository;

    private final RunStatusMapper runStatusMapper;

    public RunStatusQueryService(RunStatusRepository runStatusRepository, RunStatusMapper runStatusMapper) {
        this.runStatusRepository = runStatusRepository;
        this.runStatusMapper = runStatusMapper;
    }

    /**
     * Return a {@link List} of {@link RunStatusDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<RunStatusDTO> findByCriteria(RunStatusCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<RunStatus> specification = createSpecification(criteria);
        return runStatusMapper.toDto(runStatusRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(RunStatusCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<RunStatus> specification = createSpecification(criteria);
        return runStatusRepository.count(specification);
    }

    /**
     * Function to convert {@link RunStatusCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<RunStatus> createSpecification(RunStatusCriteria criteria) {
        Specification<RunStatus> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), RunStatus_.id),
                    buildStringSpecification(criteria.getCode(), RunStatus_.code),
                    buildStringSpecification(criteria.getName(), RunStatus_.name)
                )
            );
        }
        return specification;
    }
}
