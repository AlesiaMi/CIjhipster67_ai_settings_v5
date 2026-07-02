package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.RunStatus;
import com.mycompany.myapp.repository.RunStatusRepository;
import com.mycompany.myapp.service.dto.RunStatusDTO;
import com.mycompany.myapp.service.mapper.RunStatusMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.RunStatus}.
 */
@Service
@Transactional
public class RunStatusService {

    private static final Logger LOG = LoggerFactory.getLogger(RunStatusService.class);

    private final RunStatusRepository runStatusRepository;

    private final RunStatusMapper runStatusMapper;

    public RunStatusService(RunStatusRepository runStatusRepository, RunStatusMapper runStatusMapper) {
        this.runStatusRepository = runStatusRepository;
        this.runStatusMapper = runStatusMapper;
    }

    /**
     * Save a runStatus.
     *
     * @param runStatusDTO the entity to save.
     * @return the persisted entity.
     */
    public RunStatusDTO save(RunStatusDTO runStatusDTO) {
        LOG.debug("Request to save RunStatus : {}", runStatusDTO);
        RunStatus runStatus = runStatusMapper.toEntity(runStatusDTO);
        runStatus = runStatusRepository.save(runStatus);
        return runStatusMapper.toDto(runStatus);
    }

    /**
     * Update a runStatus.
     *
     * @param runStatusDTO the entity to save.
     * @return the persisted entity.
     */
    public RunStatusDTO update(RunStatusDTO runStatusDTO) {
        LOG.debug("Request to update RunStatus : {}", runStatusDTO);
        RunStatus runStatus = runStatusMapper.toEntity(runStatusDTO);
        runStatus = runStatusRepository.save(runStatus);
        return runStatusMapper.toDto(runStatus);
    }

    /**
     * Partially update a runStatus.
     *
     * @param runStatusDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<RunStatusDTO> partialUpdate(RunStatusDTO runStatusDTO) {
        LOG.debug("Request to partially update RunStatus : {}", runStatusDTO);

        return runStatusRepository
            .findById(runStatusDTO.getId())
            .map(existingRunStatus -> {
                runStatusMapper.partialUpdate(existingRunStatus, runStatusDTO);

                return existingRunStatus;
            })
            .map(runStatusRepository::save)
            .map(runStatusMapper::toDto);
    }

    /**
     * Get one runStatus by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<RunStatusDTO> findOne(Long id) {
        LOG.debug("Request to get RunStatus : {}", id);
        return runStatusRepository.findById(id).map(runStatusMapper::toDto);
    }

    /**
     * Delete the runStatus by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete RunStatus : {}", id);
        runStatusRepository.deleteById(id);
    }
}
