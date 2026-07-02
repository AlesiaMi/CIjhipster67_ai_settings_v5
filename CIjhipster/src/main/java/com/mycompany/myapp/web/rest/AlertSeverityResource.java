package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.repository.AlertSeverityRepository;
import com.mycompany.myapp.service.AlertSeverityQueryService;
import com.mycompany.myapp.service.AlertSeverityService;
import com.mycompany.myapp.service.criteria.AlertSeverityCriteria;
import com.mycompany.myapp.service.dto.AlertSeverityDTO;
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
 * REST controller for managing {@link com.mycompany.myapp.domain.AlertSeverity}.
 */
@RestController
@RequestMapping("/api/alert-severities")
public class AlertSeverityResource {

    private static final Logger LOG = LoggerFactory.getLogger(AlertSeverityResource.class);

    private static final String ENTITY_NAME = "alertSeverity";

    @Value("${jhipster.clientApp.name:cIjhipster}")
    private String applicationName;

    private final AlertSeverityService alertSeverityService;

    private final AlertSeverityRepository alertSeverityRepository;

    private final AlertSeverityQueryService alertSeverityQueryService;

    public AlertSeverityResource(
        AlertSeverityService alertSeverityService,
        AlertSeverityRepository alertSeverityRepository,
        AlertSeverityQueryService alertSeverityQueryService
    ) {
        this.alertSeverityService = alertSeverityService;
        this.alertSeverityRepository = alertSeverityRepository;
        this.alertSeverityQueryService = alertSeverityQueryService;
    }

    /**
     * {@code POST  /alert-severities} : Create a new alertSeverity.
     *
     * @param alertSeverityDTO the alertSeverityDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new alertSeverityDTO, or with status {@code 400 (Bad Request)} if the alertSeverity has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<AlertSeverityDTO> createAlertSeverity(@Valid @RequestBody AlertSeverityDTO alertSeverityDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save AlertSeverity : {}", alertSeverityDTO);
        if (alertSeverityDTO.getId() != null) {
            throw new BadRequestAlertException("A new alertSeverity cannot already have an ID", ENTITY_NAME, "idexists");
        }
        alertSeverityDTO = alertSeverityService.save(alertSeverityDTO);
        return ResponseEntity.created(new URI("/api/alert-severities/" + alertSeverityDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, alertSeverityDTO.getId().toString()))
            .body(alertSeverityDTO);
    }

    /**
     * {@code PUT  /alert-severities/:id} : Updates an existing alertSeverity.
     *
     * @param id the id of the alertSeverityDTO to save.
     * @param alertSeverityDTO the alertSeverityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated alertSeverityDTO,
     * or with status {@code 400 (Bad Request)} if the alertSeverityDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the alertSeverityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<AlertSeverityDTO> updateAlertSeverity(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody AlertSeverityDTO alertSeverityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update AlertSeverity : {}, {}", id, alertSeverityDTO);
        if (alertSeverityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, alertSeverityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!alertSeverityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        alertSeverityDTO = alertSeverityService.update(alertSeverityDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, alertSeverityDTO.getId().toString()))
            .body(alertSeverityDTO);
    }

    /**
     * {@code PATCH  /alert-severities/:id} : Partial updates given fields of an existing alertSeverity, field will ignore if it is null
     *
     * @param id the id of the alertSeverityDTO to save.
     * @param alertSeverityDTO the alertSeverityDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated alertSeverityDTO,
     * or with status {@code 400 (Bad Request)} if the alertSeverityDTO is not valid,
     * or with status {@code 404 (Not Found)} if the alertSeverityDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the alertSeverityDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<AlertSeverityDTO> partialUpdateAlertSeverity(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody AlertSeverityDTO alertSeverityDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update AlertSeverity partially : {}, {}", id, alertSeverityDTO);
        if (alertSeverityDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, alertSeverityDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!alertSeverityRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<AlertSeverityDTO> result = alertSeverityService.partialUpdate(alertSeverityDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, alertSeverityDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /alert-severities} : get all the Alert Severities.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Alert Severities in body.
     */
    @GetMapping("")
    public ResponseEntity<List<AlertSeverityDTO>> getAllAlertSeverities(AlertSeverityCriteria criteria) {
        LOG.debug("REST request to get AlertSeverities by criteria: {}", criteria);

        List<AlertSeverityDTO> entityList = alertSeverityQueryService.findByCriteria(criteria);
        return ResponseEntity.ok().body(entityList);
    }

    /**
     * {@code GET  /alert-severities/count} : count all the alertSeverities.
     *
     * @param criteria the criteria which the requested entities should match.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the count in body.
     */
    @GetMapping("/count")
    public ResponseEntity<Long> countAlertSeverities(AlertSeverityCriteria criteria) {
        LOG.debug("REST request to count AlertSeverities by criteria: {}", criteria);
        return ResponseEntity.ok().body(alertSeverityQueryService.countByCriteria(criteria));
    }

    /**
     * {@code GET  /alert-severities/:id} : get the "id" alertSeverity.
     *
     * @param id the id of the alertSeverityDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the alertSeverityDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AlertSeverityDTO> getAlertSeverity(@PathVariable("id") Long id) {
        LOG.debug("REST request to get AlertSeverity : {}", id);
        Optional<AlertSeverityDTO> alertSeverityDTO = alertSeverityService.findOne(id);
        return ResponseUtil.wrapOrNotFound(alertSeverityDTO);
    }

    /**
     * {@code DELETE  /alert-severities/:id} : delete the "id" alertSeverity.
     *
     * @param id the id of the alertSeverityDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlertSeverity(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete AlertSeverity : {}", id);
        alertSeverityService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
