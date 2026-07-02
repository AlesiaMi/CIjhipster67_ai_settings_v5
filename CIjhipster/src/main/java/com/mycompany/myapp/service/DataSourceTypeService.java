package com.mycompany.myapp.service;

import com.mycompany.myapp.domain.DataSourceType;
import com.mycompany.myapp.repository.DataSourceTypeRepository;
import com.mycompany.myapp.service.dto.DataSourceTypeDTO;
import com.mycompany.myapp.service.mapper.DataSourceTypeMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.mycompany.myapp.domain.DataSourceType}.
 */
@Service
@Transactional
public class DataSourceTypeService {

    private static final Logger LOG = LoggerFactory.getLogger(DataSourceTypeService.class);

    private final DataSourceTypeRepository dataSourceTypeRepository;

    private final DataSourceTypeMapper dataSourceTypeMapper;

    public DataSourceTypeService(DataSourceTypeRepository dataSourceTypeRepository, DataSourceTypeMapper dataSourceTypeMapper) {
        this.dataSourceTypeRepository = dataSourceTypeRepository;
        this.dataSourceTypeMapper = dataSourceTypeMapper;
    }

    /**
     * Save a dataSourceType.
     *
     * @param dataSourceTypeDTO the entity to save.
     * @return the persisted entity.
     */
    public DataSourceTypeDTO save(DataSourceTypeDTO dataSourceTypeDTO) {
        LOG.debug("Request to save DataSourceType : {}", dataSourceTypeDTO);
        DataSourceType dataSourceType = dataSourceTypeMapper.toEntity(dataSourceTypeDTO);
        dataSourceType = dataSourceTypeRepository.save(dataSourceType);
        return dataSourceTypeMapper.toDto(dataSourceType);
    }

    /**
     * Update a dataSourceType.
     *
     * @param dataSourceTypeDTO the entity to save.
     * @return the persisted entity.
     */
    public DataSourceTypeDTO update(DataSourceTypeDTO dataSourceTypeDTO) {
        LOG.debug("Request to update DataSourceType : {}", dataSourceTypeDTO);
        DataSourceType dataSourceType = dataSourceTypeMapper.toEntity(dataSourceTypeDTO);
        dataSourceType = dataSourceTypeRepository.save(dataSourceType);
        return dataSourceTypeMapper.toDto(dataSourceType);
    }

    /**
     * Partially update a dataSourceType.
     *
     * @param dataSourceTypeDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<DataSourceTypeDTO> partialUpdate(DataSourceTypeDTO dataSourceTypeDTO) {
        LOG.debug("Request to partially update DataSourceType : {}", dataSourceTypeDTO);

        return dataSourceTypeRepository
            .findById(dataSourceTypeDTO.getId())
            .map(existingDataSourceType -> {
                dataSourceTypeMapper.partialUpdate(existingDataSourceType, dataSourceTypeDTO);

                return existingDataSourceType;
            })
            .map(dataSourceTypeRepository::save)
            .map(dataSourceTypeMapper::toDto);
    }

    /**
     * Get one dataSourceType by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<DataSourceTypeDTO> findOne(Long id) {
        LOG.debug("Request to get DataSourceType : {}", id);
        return dataSourceTypeRepository.findById(id).map(dataSourceTypeMapper::toDto);
    }

    /**
     * Delete the dataSourceType by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete DataSourceType : {}", id);
        dataSourceTypeRepository.deleteById(id);
    }
}
