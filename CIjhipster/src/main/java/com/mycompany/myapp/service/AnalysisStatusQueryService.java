package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.AnalysisStatus;
import com.mycompany.myapp.repository.AnalysisStatusRepository;
import com.mycompany.myapp.service.criteria.AnalysisStatusCriteria;
import com.mycompany.myapp.service.dto.AnalysisStatusDTO;
import com.mycompany.myapp.service.mapper.AnalysisStatusMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link AnalysisStatus} entities in the database.
 * The main input is a {@link AnalysisStatusCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link AnalysisStatusDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AnalysisStatusQueryService extends QueryService<AnalysisStatus> {

    private static final Logger LOG = LoggerFactory.getLogger(AnalysisStatusQueryService.class);

    private final AnalysisStatusRepository analysisStatusRepository;

    private final AnalysisStatusMapper analysisStatusMapper;

    public AnalysisStatusQueryService(AnalysisStatusRepository analysisStatusRepository, AnalysisStatusMapper analysisStatusMapper) {
        this.analysisStatusRepository = analysisStatusRepository;
        this.analysisStatusMapper = analysisStatusMapper;
    }

    /**
     * Return a {@link List} of {@link AnalysisStatusDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<AnalysisStatusDTO> findByCriteria(AnalysisStatusCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<AnalysisStatus> specification = createSpecification(criteria);
        return analysisStatusMapper.toDto(analysisStatusRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AnalysisStatusCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<AnalysisStatus> specification = createSpecification(criteria);
        return analysisStatusRepository.count(specification);
    }

    /**
     * Function to convert {@link AnalysisStatusCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<AnalysisStatus> createSpecification(AnalysisStatusCriteria criteria) {
        Specification<AnalysisStatus> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), AnalysisStatus_.id),
                    buildStringSpecification(criteria.getCode(), AnalysisStatus_.code),
                    buildStringSpecification(criteria.getName(), AnalysisStatus_.name)
                )
            );
        }
        return specification;
    }
}
