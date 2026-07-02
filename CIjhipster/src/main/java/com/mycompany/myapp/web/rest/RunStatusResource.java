package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.RunStatusRepository;
import com.mycompany.myapp.service.RunStatusQueryService;
import com.mycompany.myapp.service.RunStatusService;
import com.mycompany.myapp.service.criteria.RunStatusCriteria;
import com.mycompany.myapp.service.dto.RunStatusDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.RunStatus}.
 */
@RestController
@RequestMapping("/api/run-statuses")
public class RunStatusResource {

    private static final Logger LOG = LoggerFactory.getLogger(RunStatusResource.class);

    private static final String ENTITY_NAME = "runStatus";

    @Value("${jhipster.clientApp.name:cIjhipster}")
    private String applicationName;

    private final RunStatusService runStatusService;

    private final RunStatusRepository runStatusRepository;

    private final RunStatusQueryService runStatusQueryService;

    public RunStatusResource(
        RunStatusService runStatusService,
        RunStatusRepository runStatusRepository,
        RunStatusQueryService runStatusQueryService
    ) {
        this.runStatusService = runStatusService;
        this.runStatusRepository = runStatusRepository;
        this.runStatusQueryService = runStatusQueryService;
    }

    /**
     * {@code POST  /run-statuses} : Create a new runStatus.
     *
     * @param runStatusDTO the runStatusDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new runStatusDTO, or with status {@code 400 (Bad Request)} if the runStatus has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<RunStatusDTO> createRunStatus(@Valid @RequestBody RunStatusDTO runStatusDTO) throws URISyntaxException {
        LOG.debug("REST request to save RunStatus : {}", runStatusDTO);
        if (runStatusDTO.getId() != null) {
            throw new BadRequestAlertException("A new runStatus cannot already have an ID", ENTITY_NAME, "idexists");
        }
        runStatusDTO = runStatusService.save(runStatusDTO);
        return ResponseEntity.created(new URI("/api/run-statuses/" + runStatusDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, runStatusDTO.getId().toString()))
            .body(runStatusDTO);
    }

    /**
     * {@code PUT  /run-statuses/:id} : Updates an existing runStatus.
     *
     * @param id the id of the runStatusDTO to save.
     * @param runStatusDTO the runStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated runStatusDTO,
     * or with status {@code 400 (Bad Request)} if the runStatusDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the runStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<RunStatusDTO> updateRunStatus(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody RunStatusDTO runStatusDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update RunStatus : {}, {}", id, runStatusDTO);
        if (runStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, runStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!runStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        runStatusDTO = runStatusService.update(runStatusDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, runStatusDTO.getId().toString()))
            .body(runStatusDTO);
    }

    /**
     * {@code PATCH  /run-statuses/:id} : Partial updates given fields of an existing runStatus, field will ignore if it is null
     *
     * @param id the id of the runStatusDTO to save.
     * @param runStatusDTO the runStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated runStatusDTO,
     * or with status {@code 400 (Bad Request)} if the runStatusDTO is not valid,
     * or with status {@code 404 (Not Found)} if the runStatusDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the runStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<RunStatusDTO> partialUpdateRunStatus(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody RunStatusDTO runStatusDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update RunStatus partially : {}, {}", id, runStatusDTO);
        if (runStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, runStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!runStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<RunStatusDTO> result = runStatusService.partialUpdate(runStatusDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, runStatusDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /run-statuses} : get all the Run Statuses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Run Statuses in body.
     */
    @GetMapping("")
    public ResponseEntity<List<RunStatusDTO>> getAllRunStatuses(RunStatusCriteria criteria) {
        LOG.debug("REST request to get RunStatuses by criteria: {}", criteria);

        List<RunStatusDTO> entityList = runStatusQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /run-statuses/count} : count all the runStatuses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countRunStatuses(RunStatusCriteria criteria) {
        LOG.debug("REST request to count RunStatuses by criteria: {}", criteria);
        return ResponseEntity.ok().body(runStatusQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /run-statuses/:id} : get the "id" runStatus.
     *
     * @param id the id of the runStatusDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the runStatusDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<RunStatusDTO> getRunStatus(@PathVariable("id") Long id) {
        LOG.debug("REST request to get RunStatus : {}", id);
        Optional<RunStatusDTO> runStatusDTO = runStatusService.findOne(id);
        return ResponseUtil.wrapOrNotFound(runStatusDTO);
    }

    /**
     * {@code DELETE  /run-statuses/:id} : delete the "id" runStatus.
     *
     * @param id the id of the runStatusDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRunStatus(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete RunStatus : {}", id);
        runStatusService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
