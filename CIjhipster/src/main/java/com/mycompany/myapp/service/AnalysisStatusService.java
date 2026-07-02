package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.AnalysisStatus;
import com.mycompany.myapp.repository.AnalysisStatusRepository;
import com.mycompany.myapp.service.dto.AnalysisStatusDTO;
import com.mycompany.myapp.service.mapper.AnalysisStatusMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AnalysisStatus}.
 */
@Service
@Transactional
public class AnalysisStatusService {

    private static final Logger LOG = LoggerFactory.getLogger(AnalysisStatusService.class);

    private final AnalysisStatusRepository analysisStatusRepository;

    private final AnalysisStatusMapper analysisStatusMapper;

    public AnalysisStatusService(AnalysisStatusRepository analysisStatusRepository, AnalysisStatusMapper analysisStatusMapper) {
        this.analysisStatusRepository = analysisStatusRepository;
        this.analysisStatusMapper = analysisStatusMapper;
    }

    /**
     * Save a analysisStatus.
     *
     * @param analysisStatusDTO the entity to save.
     * @return the persisted entity.
     */
    public AnalysisStatusDTO save(AnalysisStatusDTO analysisStatusDTO) {
        LOG.debug("Request to save AnalysisStatus : {}", analysisStatusDTO);
        AnalysisStatus analysisStatus = analysisStatusMapper.toEntity(analysisStatusDTO);
        analysisStatus = analysisStatusRepository.save(analysisStatus);
        return analysisStatusMapper.toDto(analysisStatus);
    }

    /**
     * Update a analysisStatus.
     *
     * @param analysisStatusDTO the entity to save.
     * @return the persisted entity.
     */
    public AnalysisStatusDTO update(AnalysisStatusDTO analysisStatusDTO) {
        LOG.debug("Request to update AnalysisStatus : {}", analysisStatusDTO);
        AnalysisStatus analysisStatus = analysisStatusMapper.toEntity(analysisStatusDTO);
        analysisStatus = analysisStatusRepository.save(analysisStatus);
        return analysisStatusMapper.toDto(analysisStatus);
    }

    /**
     * Partially update a analysisStatus.
     *
     * @param analysisStatusDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AnalysisStatusDTO> partialUpdate(AnalysisStatusDTO analysisStatusDTO) {
        LOG.debug("Request to partially update AnalysisStatus : {}", analysisStatusDTO);

        return analysisStatusRepository
            .findById(analysisStatusDTO.getId())
            .map(existingAnalysisStatus -> {
                analysisStatusMapper.partialUpdate(existingAnalysisStatus, analysisStatusDTO);

                return existingAnalysisStatus;
            })
            .map(analysisStatusRepository::save)
            .map(analysisStatusMapper::toDto);
    }

    /**
     * Get one analysisStatus by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AnalysisStatusDTO> findOne(Long id) {
        LOG.debug("Request to get AnalysisStatus : {}", id);
        return analysisStatusRepository.findById(id).map(analysisStatusMapper::toDto);
    }

    /**
     * Delete the analysisStatus by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AnalysisStatus : {}", id);
        analysisStatusRepository.deleteById(id);
    }
}
