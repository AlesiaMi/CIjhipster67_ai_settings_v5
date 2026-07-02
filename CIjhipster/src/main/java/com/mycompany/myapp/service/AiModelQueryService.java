package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.AiModel;
import com.mycompany.myapp.repository.AiModelRepository;
import com.mycompany.myapp.service.criteria.AiModelCriteria;
import com.mycompany.myapp.service.dto.AiModelDTO;
import com.mycompany.myapp.service.mapper.AiModelMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link AiModel} entities in the database.
 * The main input is a {@link AiModelCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link AiModelDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class AiModelQueryService extends QueryService<AiModel> {

    private static final Logger LOG = LoggerFactory.getLogger(AiModelQueryService.class);

    private final AiModelRepository aiModelRepository;

    private final AiModelMapper aiModelMapper;

    public AiModelQueryService(AiModelRepository aiModelRepository, AiModelMapper aiModelMapper) {
        this.aiModelRepository = aiModelRepository;
        this.aiModelMapper = aiModelMapper;
    }

    /**
     * Return a {@link List} of {@link AiModelDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<AiModelDTO> findByCriteria(AiModelCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<AiModel> specification = createSpecification(criteria);
        return aiModelMapper.toDto(aiModelRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(AiModelCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<AiModel> specification = createSpecification(criteria);
        return aiModelRepository.count(specification);
    }

    /**
     * Function to convert {@link AiModelCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<AiModel> createSpecification(AiModelCriteria criteria) {
        Specification<AiModel> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), AiModel_.id),
                    buildStringSpecification(criteria.getProvider(), AiModel_.provider),
                    buildStringSpecification(criteria.getModelName(), AiModel_.modelName),
                    buildSpecification(criteria.getIsActive(), AiModel_.isActive)
                )
            );
        }
        return specification;
    }
}
