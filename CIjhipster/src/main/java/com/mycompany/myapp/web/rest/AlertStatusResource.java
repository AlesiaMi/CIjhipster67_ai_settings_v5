package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.AlertStatusRepository;
import com.mycompany.myapp.service.AlertStatusQueryService;
import com.mycompany.myapp.service.AlertStatusService;
import com.mycompany.myapp.service.criteria.AlertStatusCriteria;
import com.mycompany.myapp.service.dto.AlertStatusDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.AlertStatus}.
 */
@RestController
@RequestMapping("/api/alert-statuses")
public class AlertStatusResource {

    private static final Logger LOG = LoggerFactory.getLogger(AlertStatusResource.class);

    private static final String ENTITY_NAME = "alertStatus";

    @Value("${jhipster.clientApp.name:cIjhipster}")
    private String applicationName;

    private final AlertStatusService alertStatusService;

    private final AlertStatusRepository alertStatusRepository;

    private final AlertStatusQueryService alertStatusQueryService;

    public AlertStatusResource(
        AlertStatusService alertStatusService,
        AlertStatusRepository alertStatusRepository,
        AlertStatusQueryService alertStatusQueryService
    ) {
        this.alertStatusService = alertStatusService;
        this.alertStatusRepository = alertStatusRepository;
        this.alertStatusQueryService = alertStatusQueryService;
    }

    /**
     * {@code POST  /alert-statuses} : Create a new alertStatus.
     *
     * @param alertStatusDTO the alertStatusDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new alertStatusDTO, or with status {@code 400 (Bad Request)} if the alertStatus has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AlertStatusDTO> createAlertStatus(@Valid @RequestBody AlertStatusDTO alertStatusDTO) throws URISyntaxException {
        LOG.debug("REST request to save AlertStatus : {}", alertStatusDTO);
        if (alertStatusDTO.getId() != null) {
            throw new BadRequestAlertException("A new alertStatus cannot already have an ID", ENTITY_NAME, "idexists");
        }
        alertStatusDTO = alertStatusService.save(alertStatusDTO);
        return ResponseEntity.created(new URI("/api/alert-statuses/" + alertStatusDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, alertStatusDTO.getId().toString()))
            .body(alertStatusDTO);
    }

    /**
     * {@code PUT  /alert-statuses/:id} : Updates an existing alertStatus.
     *
     * @param id the id of the alertStatusDTO to save.
     * @param alertStatusDTO the alertStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated alertStatusDTO,
     * or with status {@code 400 (Bad Request)} if the alertStatusDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the alertStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AlertStatusDTO> updateAlertStatus(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AlertStatusDTO alertStatusDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update AlertStatus : {}, {}", id, alertStatusDTO);
        if (alertStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, alertStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!alertStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        alertStatusDTO = alertStatusService.update(alertStatusDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, alertStatusDTO.getId().toString()))
            .body(alertStatusDTO);
    }

    /**
     * {@code PATCH  /alert-statuses/:id} : Partial updates given fields of an existing alertStatus, field will ignore if it is null
     *
     * @param id the id of the alertStatusDTO to save.
     * @param alertStatusDTO the alertStatusDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated alertStatusDTO,
     * or with status {@code 400 (Bad Request)} if the alertStatusDTO is not valid,
     * or with status {@code 404 (Not Found)} if the alertStatusDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the alertStatusDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AlertStatusDTO> partialUpdateAlertStatus(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AlertStatusDTO alertStatusDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AlertStatus partially : {}, {}", id, alertStatusDTO);
        if (alertStatusDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, alertStatusDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!alertStatusRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AlertStatusDTO> result = alertStatusService.partialUpdate(alertStatusDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, alertStatusDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /alert-statuses} : get all the Alert Statuses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Alert Statuses in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AlertStatusDTO>> getAllAlertStatuses(AlertStatusCriteria criteria) {
        LOG.debug("REST request to get AlertStatuses by criteria: {}", criteria);

        List<AlertStatusDTO> entityList = alertStatusQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /alert-statuses/count} : count all the alertStatuses.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAlertStatuses(AlertStatusCriteria criteria) {
        LOG.debug("REST request to count AlertStatuses by criteria: {}", criteria);
        return ResponseEntity.ok().body(alertStatusQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /alert-statuses/:id} : get the "id" alertStatus.
     *
     * @param id the id of the alertStatusDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the alertStatusDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AlertStatusDTO> getAlertStatus(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AlertStatus : {}", id);
        Optional<AlertStatusDTO> alertStatusDTO = alertStatusService.findOne(id);
        return ResponseUtil.wrapOrNotFound(alertStatusDTO);
    }

    /**
     * {@code DELETE  /alert-statuses/:id} : delete the "id" alertStatus.
     *
     * @param id the id of the alertStatusDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlertStatus(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AlertStatus : {}", id);
        alertStatusService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
