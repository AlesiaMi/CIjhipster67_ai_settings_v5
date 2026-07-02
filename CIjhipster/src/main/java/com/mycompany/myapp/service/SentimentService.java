package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.Sentiment;
import com.mycompany.myapp.repository.SentimentRepository;
import com.mycompany.myapp.service.dto.SentimentDTO;
import com.mycompany.myapp.service.mapper.SentimentMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.Sentiment}.
 */
@Service
@Transactional
public class SentimentService {

    private static final Logger LOG = LoggerFactory.getLogger(SentimentService.class);

    private final SentimentRepository sentimentRepository;

    private final SentimentMapper sentimentMapper;

    public SentimentService(SentimentRepository sentimentRepository, SentimentMapper sentimentMapper) {
        this.sentimentRepository = sentimentRepository;
        this.sentimentMapper = sentimentMapper;
    }

    /**
     * Save a sentiment.
     *
     * @param sentimentDTO the entity to save.
     * @return the persisted entity.
     */
    public SentimentDTO save(SentimentDTO sentimentDTO) {
        LOG.debug("Request to save Sentiment : {}", sentimentDTO);
        Sentiment sentiment = sentimentMapper.toEntity(sentimentDTO);
        sentiment = sentimentRepository.save(sentiment);
        return sentimentMapper.toDto(sentiment);
    }

    /**
     * Update a sentiment.
     *
     * @param sentimentDTO the entity to save.
     * @return the persisted entity.
     */
    public SentimentDTO update(SentimentDTO sentimentDTO) {
        LOG.debug("Request to update Sentiment : {}", sentimentDTO);
        Sentiment sentiment = sentimentMapper.toEntity(sentimentDTO);
        sentiment = sentimentRepository.save(sentiment);
        return sentimentMapper.toDto(sentiment);
    }

    /**
     * Partially update a sentiment.
     *
     * @param sentimentDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SentimentDTO> partialUpdate(SentimentDTO sentimentDTO) {
        LOG.debug("Request to partially update Sentiment : {}", sentimentDTO);

        return sentimentRepository
            .findById(sentimentDTO.getId())
            .map(existingSentiment -> {
                sentimentMapper.partialUpdate(existingSentiment, sentimentDTO);

                return existingSentiment;
            })
            .map(sentimentRepository::save)
            .map(sentimentMapper::toDto);
    }

    /**
     * Get one sentiment by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SentimentDTO> findOne(Long id) {
        LOG.debug("Request to get Sentiment : {}", id);
        return sentimentRepository.findById(id).map(sentimentMapper::toDto);
    }

    /**
     * Delete the sentiment by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Sentiment : {}", id);
        sentimentRepository.deleteById(id);
    }
}
