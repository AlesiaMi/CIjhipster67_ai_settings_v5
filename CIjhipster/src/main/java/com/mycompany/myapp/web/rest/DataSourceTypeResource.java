package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.DataSourceTypeRepository;
import com.mycompany.myapp.service.DataSourceTypeQueryService;
import com.mycompany.myapp.service.DataSourceTypeService;
import com.mycompany.myapp.service.criteria.DataSourceTypeCriteria;
import com.mycompany.myapp.service.dto.DataSourceTypeDTO;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.DataSourceType}.
 */
@RestController
@RequestMapping("/api/data-source-types")
public class DataSourceTypeResource {

    private static final Logger LOG = LoggerFactory.getLogger(DataSourceTypeResource.class);

    private static final String ENTITY_NAME = "dataSourceType";

    @Value("${jhipster.clientApp.name:cIjhipster}")
    private String applicationName;

    private final DataSourceTypeService dataSourceTypeService;

    private final DataSourceTypeRepository dataSourceTypeRepository;

    private final DataSourceTypeQueryService dataSourceTypeQueryService;

    public DataSourceTypeResource(
        DataSourceTypeService dataSourceTypeService,
        DataSourceTypeRepository dataSourceTypeRepository,
        DataSourceTypeQueryService dataSourceTypeQueryService
    ) {
        this.dataSourceTypeService = dataSourceTypeService;
        this.dataSourceTypeRepository = dataSourceTypeRepository;
        this.dataSourceTypeQueryService = dataSourceTypeQueryService;
    }

    /**
     * {@code POST  /data-source-types} : Create a new dataSourceType.
     *
     * @param dataSourceTypeDTO the dataSourceTypeDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new dataSourceTypeDTO, or with status {@code 400 (Bad Request)} if the dataSourceType has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<DataSourceTypeDTO> createDataSourceType(@Valid @RequestBody DataSourceTypeDTO dataSourceTypeDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save DataSourceType : {}", dataSourceTypeDTO);
        if (dataSourceTypeDTO.getId() != null) {
            throw new BadRequestAlertException("A new dataSourceType cannot already have an ID", ENTITY_NAME, "idexists");
        }
        dataSourceTypeDTO = dataSourceTypeService.save(dataSourceTypeDTO);
        return ResponseEntity.created(new URI("/api/data-source-types/" + dataSourceTypeDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, dataSourceTypeDTO.getId().toString()))
            .body(dataSourceTypeDTO);
    }

    /**
     * {@code PUT  /data-source-types/:id} : Updates an existing dataSourceType.
     *
     * @param id the id of the dataSourceTypeDTO to save.
     * @param dataSourceTypeDTO the dataSourceTypeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated dataSourceTypeDTO,
     * or with status {@code 400 (Bad Request)} if the dataSourceTypeDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the dataSourceTypeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DataSourceTypeDTO> updateDataSourceType(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DataSourceTypeDTO dataSourceTypeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update DataSourceType : {}, {}", id, dataSourceTypeDTO);
        if (dataSourceTypeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dataSourceTypeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!dataSourceTypeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        dataSourceTypeDTO = dataSourceTypeService.update(dataSourceTypeDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dataSourceTypeDTO.getId().toString()))
            .body(dataSourceTypeDTO);
    }

    /**
     * {@code PATCH  /data-source-types/:id} : Partial updates given fields of an existing dataSourceType, field will ignore if it is null
     *
     * @param id the id of the dataSourceTypeDTO to save.
     * @param dataSourceTypeDTO the dataSourceTypeDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated dataSourceTypeDTO,
     * or with status {@code 400 (Bad Request)} if the dataSourceTypeDTO is not valid,
     * or with status {@code 404 (Not Found)} if the dataSourceTypeDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the dataSourceTypeDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<DataSourceTypeDTO> partialUpdateDataSourceType(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DataSourceTypeDTO dataSourceTypeDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update DataSourceType partially : {}, {}", id, dataSourceTypeDTO);
        if (dataSourceTypeDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, dataSourceTypeDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!dataSourceTypeRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DataSourceTypeDTO> result = dataSourceTypeService.partialUpdate(dataSourceTypeDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, dataSourceTypeDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /data-source-types} : get all the Data Source Types.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Data Source Types in body.
     */
    @GetMapping("")
    public ResponseEntity<List<DataSourceTypeDTO>> getAllDataSourceTypes(DataSourceTypeCriteria criteria) {
        LOG.debug("REST request to get DataSourceTypes by criteria: {}", criteria);

        List<DataSourceTypeDTO> entityList = dataSourceTypeQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /data-source-types/count} : count all the dataSourceTypes.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countDataSourceTypes(DataSourceTypeCriteria criteria) {
        LOG.debug("REST request to count DataSourceTypes by criteria: {}", criteria);
        return ResponseEntity.ok().body(dataSourceTypeQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /data-source-types/:id} : get the "id" dataSourceType.
     *
     * @param id the id of the dataSourceTypeDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the dataSourceTypeDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DataSourceTypeDTO> getDataSourceType(@PathVariable("id") Long id) {
        LOG.debug("REST request to get DataSourceType : {}", id);
        Optional<DataSourceTypeDTO> dataSourceTypeDTO = dataSourceTypeService.findOne(id);
        return ResponseUtil.wrapOrNotFound(dataSourceTypeDTO);
    }

    /**
     * {@code DELETE  /data-source-types/:id} : delete the "id" dataSourceType.
     *
     * @param id the id of the dataSourceTypeDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDataSourceType(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete DataSourceType : {}", id);
        dataSourceTypeService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
