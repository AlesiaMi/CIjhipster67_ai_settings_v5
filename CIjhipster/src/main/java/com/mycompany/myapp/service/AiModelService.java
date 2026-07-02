package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.AiModel;
import com.mycompany.myapp.repository.AiModelRepository;
import com.mycompany.myapp.service.dto.AiModelDTO;
import com.mycompany.myapp.service.mapper.AiModelMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.AiModel}.
 */
@Service
@Transactional
public class AiModelService {

    private static final Logger LOG = LoggerFactory.getLogger(AiModelService.class);

    private final AiModelRepository aiModelRepository;

    private final AiModelMapper aiModelMapper;

    public AiModelService(AiModelRepository aiModelRepository, AiModelMapper aiModelMapper) {
        this.aiModelRepository = aiModelRepository;
        this.aiModelMapper = aiModelMapper;
    }

    /**
     * Save a aiModel.
     *
     * @param aiModelDTO the entity to save.
     * @return the persisted entity.
     */
    public AiModelDTO save(AiModelDTO aiModelDTO) {
        LOG.debug("Request to save AiModel : {}", aiModelDTO);
        AiModel aiModel = aiModelMapper.toEntity(aiModelDTO);
        aiModel = aiModelRepository.save(aiModel);
        return aiModelMapper.toDto(aiModel);
    }

    /**
     * Update a aiModel.
     *
     * @param aiModelDTO the entity to save.
     * @return the persisted entity.
     */
    public AiModelDTO update(AiModelDTO aiModelDTO) {
        LOG.debug("Request to update AiModel : {}", aiModelDTO);
        AiModel aiModel = aiModelMapper.toEntity(aiModelDTO);
        aiModel = aiModelRepository.save(aiModel);
        return aiModelMapper.toDto(aiModel);
    }

    /**
     * Partially update a aiModel.
     *
     * @param aiModelDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AiModelDTO> partialUpdate(AiModelDTO aiModelDTO) {
        LOG.debug("Request to partially update AiModel : {}", aiModelDTO);

        return aiModelRepository
            .findById(aiModelDTO.getId())
            .map(existingAiModel -> {
                aiModelMapper.partialUpdate(existingAiModel, aiModelDTO);

                return existingAiModel;
            })
            .map(aiModelRepository::save)
            .map(aiModelMapper::toDto);
    }

    /**
     * Get one aiModel by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AiModelDTO> findOne(Long id) {
        LOG.debug("Request to get AiModel : {}", id);
        return aiModelRepository.findById(id).map(aiModelMapper::toDto);
    }

    /**
     * Delete the aiModel by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete AiModel : {}", id);
        aiModelRepository.deleteById(id);
    }
}
