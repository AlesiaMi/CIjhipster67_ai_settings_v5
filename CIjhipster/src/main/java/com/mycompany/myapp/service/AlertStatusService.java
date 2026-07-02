package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.AlertStatus;
import com.mycompany.myapp.repository.AlertStatusRepository;
import com.mycompany.myapp.service.dto.AlertStatusDTO;
import com.mycompany.myapp.service.mapper.AlertStatusMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AlertStatus}.
 */
@Service
@Transactional
public class AlertStatusService {

    private static final Logger LOG = LoggerFactory.getLogger(AlertStatusService.class);

    private final AlertStatusRepository alertStatusRepository;

    private final AlertStatusMapper alertStatusMapper;

    public AlertStatusService(AlertStatusRepository alertStatusRepository, AlertStatusMapper alertStatusMapper) {
        this.alertStatusRepository = alertStatusRepository;
        this.alertStatusMapper = alertStatusMapper;
    }

    /**
     * Save a alertStatus.
     *
     * @param alertStatusDTO the entity to save.
     * @return the persisted entity.
     */
    public AlertStatusDTO save(AlertStatusDTO alertStatusDTO) {
        LOG.debug("Request to save AlertStatus : {}", alertStatusDTO);
        AlertStatus alertStatus = alertStatusMapper.toEntity(alertStatusDTO);
        alertStatus = alertStatusRepository.save(alertStatus);
        return alertStatusMapper.toDto(alertStatus);
    }

    /**
     * Update a alertStatus.
     *
     * @param alertStatusDTO the entity to save.
     * @return the persisted entity.
     */
    public AlertStatusDTO update(AlertStatusDTO alertStatusDTO) {
        LOG.debug("Request to update AlertStatus : {}", alertStatusDTO);
        AlertStatus alertStatus = alertStatusMapper.toEntity(alertStatusDTO);
        alertStatus = alertStatusRepository.save(alertStatus);
        return alertStatusMapper.toDto(alertStatus);
    }

    /**
     * Partially update a alertStatus.
     *
     * @param alertStatusDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AlertStatusDTO> partialUpdate(AlertStatusDTO alertStatusDTO) {
        LOG.debug("Request to partially update AlertStatus : {}", alertStatusDTO);

        return alertStatusRepository
            .findById(alertStatusDTO.getId())
            .map(existingAlertStatus -> {
                alertStatusMapper.partialUpdate(existingAlertStatus, alertStatusDTO);

                return existingAlertStatus;
            })
            .map(alertStatusRepository::save)
            .map(alertStatusMapper::toDto);
    }

    /**
     * Get one alertStatus by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AlertStatusDTO> findOne(Long id) {
        LOG.debug("Request to get AlertStatus : {}", id);
        return alertStatusRepository.findById(id).map(alertStatusMapper::toDto);
    }

    /**
     * Delete the alertStatus by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AlertStatus : {}", id);
        alertStatusRepository.deleteById(id);
    }
}
