package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.AnalysisStatusRepository;
import com.mycompany.myapp.service.AnalysisStatusQueryService;
import com.mycompany.myapp.service.AnalysisStatusService;
import com.mycompany.myapp.service.criteria.AnalysisStatusCriteria;
import com.mycompany.myapp.service.dto.AnalysisStatusDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.AnalysisStatus}.
 */
@RestController
@RequestMapping("/api/analysis-statuses")
public class AnalysisStatusResource {

    private static final Logger LOG = LoggerFactory.getLogger(AnalysisStatusResource.class);

    private static final String ENTITY_NAME = "analysisStatus";

    @Value("${jhipster.clientApp.name:cIjhipster}")
    private String applicationName;

    private final AnalysisStatusService analysisStatusService;

    private final AnalysisStatusRepository analysisStatusRepository;

    private final AnalysisStatusQueryService analysisStatusQueryService;

    public AnalysisStatusResource(
        AnalysisStatusService analysisStatusService,
        AnalysisStatusRepository analysisStatusRepository,
        AnalysisStatusQueryService analysisStatusQueryService
    ) {
        this.analysisStatusService = analysisStatusService;
        this.analysisStatusRepository = analysisStatusRepository;
        this.analysisStatusQueryService = analysisStatusQueryService;
    }

    /**
     * {@code POST  /analysis-statuses} : Create a new analysisStatus.
     *
     * @param analysisStatusDTO the analysisStatusDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new analysisStatusDTO, or with status {@code 400 (Bad Request)} if the analysisStatus has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AnalysisStatusDTO> createAnalysisStatus(@Valid @RequestBody AnalysisStatusDTO analysisStatusDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save AnalysisStatus : {}", analysisStatusDTO);
        if (analysisStatusDTO.getId() != null) {
            throw new BadRequestAlertException("A new analysisStatus cannot already have an ID", ENTITY_NAME, "idexists");
        }
        analysisStatusDTO = analysisStatusService.save(analysisStatusDTO);
        return ResponseEntity.created(new URI("/api/analysis-statuses/" + analysisStatusDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, analysisStatusDTO.getId().toString()))
            .body(analysisStatusDTO);
    }

    /**
     * {@code PUT  /analysis-statuses/:id} : Updates an existing analysisStatus.
     *
     * @param id the id of the analysisStatusDTO to save.
     * @param analysisStatusDTO the analysisStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated analysisStatusDTO,
     * or with status {@code 400 (Bad Request)} if the analysisStatusDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the analysisStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AnalysisStatusDTO> updateAnalysisStatus(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AnalysisStatusDTO analysisStatusDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update AnalysisStatus : {}, {}", id, analysisStatusDTO);
        if (analysisStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, analysisStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!analysisStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        analysisStatusDTO = analysisStatusService.update(analysisStatusDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, analysisStatusDTO.getId().toString()))
            .body(analysisStatusDTO);
    }

    /**
     * {@code PATCH  /analysis-statuses/:id} : Partial updates given fields of an existing analysisStatus, field will ignore if it is null
     *
     * @param id the id of the analysisStatusDTO to save.
     * @param analysisStatusDTO the analysisStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated analysisStatusDTO,
     * or with status {@code 400 (Bad Request)} if the analysisStatusDTO is not valid,
     * or with status {@code 404 (Not Found)} if the analysisStatusDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the analysisStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AnalysisStatusDTO> partialUpdateAnalysisStatus(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AnalysisStatusDTO analysisStatusDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AnalysisStatus partially : {}, {}", id, analysisStatusDTO);
        if (analysisStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, analysisStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!analysisStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AnalysisStatusDTO> result = analysisStatusService.partialUpdate(analysisStatusDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, analysisStatusDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /analysis-statuses} : get all the Analysis Statuses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Analysis Statuses in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AnalysisStatusDTO>> getAllAnalysisStatuses(AnalysisStatusCriteria criteria) {
        LOG.debug("REST request to get AnalysisStatuses by criteria: {}", criteria);

        List<AnalysisStatusDTO> entityList = analysisStatusQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /analysis-statuses/count} : count all the analysisStatuses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAnalysisStatuses(AnalysisStatusCriteria criteria) {
        LOG.debug("REST request to count AnalysisStatuses by criteria: {}", criteria);
        return ResponseEntity.ok().body(analysisStatusQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /analysis-statuses/:id} : get the "id" analysisStatus.
     *
     * @param id the id of the analysisStatusDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the analysisStatusDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AnalysisStatusDTO> getAnalysisStatus(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AnalysisStatus : {}", id);
        Optional<AnalysisStatusDTO> analysisStatusDTO = analysisStatusService.findOne(id);
        return ResponseUtil.wrapOrNotFound(analysisStatusDTO);
    }

    /**
     * {@code DELETE  /analysis-statuses/:id} : delete the "id" analysisStatus.
     *
     * @param id the id of the analysisStatusDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnalysisStatus(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AnalysisStatus : {}", id);
        analysisStatusService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
