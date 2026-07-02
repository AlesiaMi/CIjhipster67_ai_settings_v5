package com.mycompany.myapp.web.rest;

import com.mycompany.myapp.domain.Sentiment;
import com.mycompany.myapp.repository.SentimentRepository;
import com.mycompany.myapp.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.mycompany.myapp.domain.Sentiment}.
 */
@RestController
@RequestMapping("/api/sentiments")
@Transactional
public class SentimentResource {

    private static final Logger LOG = LoggerFactory.getLogger(SentimentResource.class);

    private static final String ENTITY_NAME = "sentiment";

    @Value("${jhipster.clientApp.name:cIjhipster}")
    private String applicationName;

    private final SentimentRepository sentimentRepository;

    public SentimentResource(SentimentRepository sentimentRepository) {
        this.sentimentRepository = sentimentRepository;
    }

    /**
     * {@code POST  /sentiments} : Create a new sentiment.
     *
     * @param sentiment the sentiment to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new sentiment, or with status {@code 400 (Bad Request)} if the sentiment has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<Sentiment> createSentiment(@Valid @RequestBody Sentiment sentiment) throws URISyntaxException {
        LOG.debug("REST request to save Sentiment : {}", sentiment);
        if (sentiment.getId() != null) {
            throw new BadRequestAlertException("A new sentiment cannot already have an ID", ENTITY_NAME, "idexists");
        }
        sentiment = sentimentRepository.save(sentiment);
        return ResponseEntity.created(new URI("/api/sentiments/" + sentiment.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, sentiment.getId().toString()))
            .body(sentiment);
    }

    /**
     * {@code PUT  /sentiments/:id} : Updates an existing sentiment.
     *
     * @param id the id of the sentiment to save.
     * @param sentiment the sentiment to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sentiment,
     * or with status {@code 400 (Bad Request)} if the sentiment is not valid,
     * or with status {@code 500 (Internal Server Error)} if the sentiment couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Sentiment> updateSentiment(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody Sentiment sentiment
    ) throws URISyntaxException {
        LOG.debug("REST request to update Sentiment : {}, {}", id, sentiment);
        if (sentiment.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sentiment.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sentimentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        sentiment = sentimentRepository.save(sentiment);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, sentiment.getId().toString()))
            .body(sentiment);
    }

    /**
     * {@code PATCH  /sentiments/:id} : Partial updates given fields of an existing sentiment, field will ignore if it is null
     *
     * @param id the id of the sentiment to save.
     * @param sentiment the sentiment to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated sentiment,
     * or with status {@code 400 (Bad Request)} if the sentiment is not valid,
     * or with status {@code 404 (Not Found)} if the sentiment is not found,
     * or with status {@code 500 (Internal Server Error)} if the sentiment couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<Sentiment> partialUpdateSentiment(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody Sentiment sentiment
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Sentiment partially : {}, {}", id, sentiment);
        if (sentiment.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, sentiment.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!sentimentRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<Sentiment> result = sentimentRepository
            .findById(sentiment.getId())
            .map(existingSentiment -> {
                updateIfPresent(existingSentiment::setCode, sentiment.getCode());
                updateIfPresent(existingSentiment::setName, sentiment.getName());

                return existingSentiment;
            })
            .map(sentimentRepository::save);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, sentiment.getId().toString())
        );
    }

    /**
     * {@code GET  /sentiments} : get all the Sentiments.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Sentiments in body.
     */
    @GetMapping("")
    public List<Sentiment> getAllSentiments() {
        LOG.debug("REST request to get all Sentiments");
        return sentimentRepository.findAll();
    }

    /**
     * {@code GET  /sentiments/:id} : get the "id" sentiment.
     *
     * @param id the id of the sentiment to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the sentiment, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Sentiment> getSentiment(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Sentiment : {}", id);
        Optional<Sentiment> sentiment = sentimentRepository.findById(id);
        return ResponseUtil.wrapOrNotFound(sentiment);
    }

    /**
     * {@code DELETE  /sentiments/:id} : delete the "id" sentiment.
     *
     * @param id the id of the sentiment to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSentiment(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Sentiment : {}", id);
        sentimentRepository.deleteById(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }

    private <T> void updateIfPresent(Consumer<T> setter, T value) {
        if (value != null) {
            setter.accept(value);
        }
    }
}
