package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.*; // for static metamodels
import com.mycompany.myapp.domain.Sentiment;
import com.mycompany.myapp.repository.SentimentRepository;
import com.mycompany.myapp.service.criteria.SentimentCriteria;
import com.mycompany.myapp.service.dto.SentimentDTO;
import com.mycompany.myapp.service.mapper.SentimentMapper;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Sentiment} entities in the database.
 * The main input is a {@link SentimentCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link List} of {@link SentimentDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class SentimentQueryService extends QueryService<Sentiment> {

    private static final Logger LOG = LoggerFactory.getLogger(SentimentQueryService.class);

    private final SentimentRepository sentimentRepository;

    private final SentimentMapper sentimentMapper;

    public SentimentQueryService(SentimentRepository sentimentRepository, SentimentMapper sentimentMapper) {
        this.sentimentRepository = sentimentRepository;
        this.sentimentMapper = sentimentMapper;
    }

    /**
     * Return a {@link List} of {@link SentimentDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public List<SentimentDTO> findByCriteria(SentimentCriteria criteria) {
        LOG.debug("find by criteria : {}", criteria);
        final Specification<Sentiment> specification = createSpecification(criteria);
        return sentimentMapper.toDto(sentimentRepository.findAll(specification));
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(SentimentCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Sentiment> specification = createSpecification(criteria);
        return sentimentRepository.count(specification);
    }

    /**
     * Function to convert {@link SentimentCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Sentiment> createSpecification(SentimentCriteria criteria) {
        Specification<Sentiment> specification = Specification.unrestricted();
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = specification.and(
                Specification.allOf(
                    Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : Specification.unrestricted(),
                    buildRangeSpecification(criteria.getId(), Sentiment_.id),
                    buildStringSpecification(criteria.getCode(), Sentiment_.code),
                    buildStringSpecification(criteria.getName(), Sentiment_.name)
                )
            );
        }
        return specification;
    }
}
