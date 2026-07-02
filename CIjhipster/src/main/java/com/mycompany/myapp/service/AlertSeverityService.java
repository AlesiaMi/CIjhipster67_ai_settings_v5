package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.AlertSeverity;
import com.mycompany.myapp.repository.AlertSeverityRepository;
import com.mycompany.myapp.service.dto.AlertSeverityDTO;
import com.mycompany.myapp.service.mapper.AlertSeverityMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AlertSeverity}.
 */
@Service
@Transactional
public class AlertSeverityService {

    private static final Logger LOG = LoggerFactory.getLogger(AlertSeverityService.class);

    private final AlertSeverityRepository alertSeverityRepository;

    private final AlertSeverityMapper alertSeverityMapper;

    public AlertSeverityService(AlertSeverityRepository alertSeverityRepository, AlertSeverityMapper alertSeverityMapper) {
        this.alertSeverityRepository = alertSeverityRepository;
        this.alertSeverityMapper = alertSeverityMapper;
    }

    /**
     * Save a alertSeverity.
     *
     * @param alertSeverityDTO the entity to save.
     * @return the persisted entity.
     */
    public AlertSeverityDTO save(AlertSeverityDTO alertSeverityDTO) {
        LOG.debug("Request to save AlertSeverity : {}", alertSeverityDTO);
        AlertSeverity alertSeverity = alertSeverityMapper.toEntity(alertSeverityDTO);
        alertSeverity = alertSeverityRepository.save(alertSeverity);
        return alertSeverityMapper.toDto(alertSeverity);
    }

    /**
     * Update a alertSeverity.
     *
     * @param alertSeverityDTO the entity to save.
     * @return the persisted entity.
     */
    public AlertSeverityDTO update(AlertSeverityDTO alertSeverityDTO) {
        LOG.debug("Request to update AlertSeverity : {}", alertSeverityDTO);
        AlertSeverity alertSeverity = alertSeverityMapper.toEntity(alertSeverityDTO);
        alertSeverity = alertSeverityRepository.save(alertSeverity);
        return alertSeverityMapper.toDto(alertSeverity);
    }

    /**
     * Partially update a alertSeverity.
     *
     * @param alertSeverityDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AlertSeverityDTO> partialUpdate(AlertSeverityDTO alertSeverityDTO) {
        LOG.debug("Request to partially update AlertSeverity : {}", alertSeverityDTO);

        return alertSeverityRepository
            .findById(alertSeverityDTO.getId())
            .map(existingAlertSeverity -> {
                alertSeverityMapper.partialUpdate(existingAlertSeverity, alertSeverityDTO);

                return existingAlertSeverity;
            })
            .map(alertSeverityRepository::save)
            .map(alertSeverityMapper::toDto);
    }

    /**
     * Get one alertSeverity by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AlertSeverityDTO> findOne(Long id) {
        LOG.debug("Request to get AlertSeverity : {}", id);
        return alertSeverityRepository.findById(id).map(alertSeverityMapper::toDto);
    }

    /**
     * Delete the alertSeverity by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AlertSeverity : {}", id);
        alertSeverityRepository.deleteById(id);
    }
}
