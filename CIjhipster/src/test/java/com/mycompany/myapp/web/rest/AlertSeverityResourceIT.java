package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AlertSeverityAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AlertSeverity;
import com.mycompany.myapp.repository.AlertSeverityRepository;
import com.mycompany.myapp.service.dto.AlertSeverityDTO;
import com.mycompany.myapp.service.mapper.AlertSeverityMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link AlertSeverityResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AlertSeverityResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/alert-severities";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AlertSeverityRepository alertSeverityRepository;

    @Autowired
    private AlertSeverityMapper alertSeverityMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAlertSeverityMockMvc;

    private AlertSeverity alertSeverity;

    private AlertSeverity insertedAlertSeverity;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlertSeverity createEntity() {
        return new AlertSeverity().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlertSeverity createUpdatedEntity() {
        return new AlertSeverity().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        alertSeverity = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAlertSeverity != null) {
            alertSeverityRepository.delete(insertedAlertSeverity);
            insertedAlertSeverity = null;
        }
    }

    @Test
    @Transactional
    void createAlertSeverity() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);
        var returnedAlertSeverityDTO = om.readValue(
            restAlertSeverityMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertSeverityDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AlertSeverityDTO.class
        );

        // Validate the AlertSeverity in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAlertSeverity = alertSeverityMapper.toEntity(returnedAlertSeverityDTO);
        assertAlertSeverityUpdatableFieldsEquals(returnedAlertSeverity, getPersistedAlertSeverity(returnedAlertSeverity));

        insertedAlertSeverity = returnedAlertSeverity;
    }

    @Test
    @Transactional
    void createAlertSeverityWithExistingId() throws Exception {
        // Create the AlertSeverity with an existing ID
        alertSeverity.setId(1L);
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAlertSeverityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertSeverityDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        alertSeverity.setCode(null);

        // Create the AlertSeverity, which fails.
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        restAlertSeverityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertSeverityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        alertSeverity.setName(null);

        // Create the AlertSeverity, which fails.
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        restAlertSeverityMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertSeverityDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAlertSeverities() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList
        restAlertSeverityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(alertSeverity.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getAlertSeverity() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get the alertSeverity
        restAlertSeverityMockMvc
            .perform(get(ENTITY_API_URL_ID, alertSeverity.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(alertSeverity.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getAlertSeveritiesByIdFiltering() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        Long id = alertSeverity.getId();

        defaultAlertSeverityFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAlertSeverityFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAlertSeverityFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where code equals to
        defaultAlertSeverityFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where code in
        defaultAlertSeverityFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where code is not null
        defaultAlertSeverityFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where code contains
        defaultAlertSeverityFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where code does not contain
        defaultAlertSeverityFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where name equals to
        defaultAlertSeverityFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where name in
        defaultAlertSeverityFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where name is not null
        defaultAlertSeverityFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where name contains
        defaultAlertSeverityFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAlertSeveritiesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        // Get all the alertSeverityList where name does not contain
        defaultAlertSeverityFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultAlertSeverityFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAlertSeverityShouldBeFound(shouldBeFound);
        defaultAlertSeverityShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAlertSeverityShouldBeFound(String filter) throws Exception {
        restAlertSeverityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(alertSeverity.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));

        // Check, that the count call also returns 1
        restAlertSeverityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAlertSeverityShouldNotBeFound(String filter) throws Exception {
        restAlertSeverityMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAlertSeverityMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAlertSeverity() throws Exception {
        // Get the alertSeverity
        restAlertSeverityMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAlertSeverity() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the alertSeverity
        AlertSeverity updatedAlertSeverity = alertSeverityRepository.findById(alertSeverity.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAlertSeverity are not directly saved in db
        em.detach(updatedAlertSeverity);
        updatedAlertSeverity.code(UPDATED_CODE).name(UPDATED_NAME);
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(updatedAlertSeverity);

        restAlertSeverityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, alertSeverityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(alertSeverityDTO))
            )
            .andExpect(status().isOk());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAlertSeverityToMatchAllProperties(updatedAlertSeverity);
    }

    @Test
    @Transactional
    void putNonExistingAlertSeverity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertSeverity.setId(longCount.incrementAndGet());

        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAlertSeverityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, alertSeverityDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(alertSeverityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAlertSeverity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertSeverity.setId(longCount.incrementAndGet());

        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertSeverityMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(alertSeverityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAlertSeverity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertSeverity.setId(longCount.incrementAndGet());

        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertSeverityMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertSeverityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAlertSeverityWithPatch() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the alertSeverity using partial update
        AlertSeverity partialUpdatedAlertSeverity = new AlertSeverity();
        partialUpdatedAlertSeverity.setId(alertSeverity.getId());

        partialUpdatedAlertSeverity.code(UPDATED_CODE).name(UPDATED_NAME);

        restAlertSeverityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAlertSeverity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAlertSeverity))
            )
            .andExpect(status().isOk());

        // Validate the AlertSeverity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAlertSeverityUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAlertSeverity, alertSeverity),
            getPersistedAlertSeverity(alertSeverity)
        );
    }

    @Test
    @Transactional
    void fullUpdateAlertSeverityWithPatch() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the alertSeverity using partial update
        AlertSeverity partialUpdatedAlertSeverity = new AlertSeverity();
        partialUpdatedAlertSeverity.setId(alertSeverity.getId());

        partialUpdatedAlertSeverity.code(UPDATED_CODE).name(UPDATED_NAME);

        restAlertSeverityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAlertSeverity.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAlertSeverity))
            )
            .andExpect(status().isOk());

        // Validate the AlertSeverity in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAlertSeverityUpdatableFieldsEquals(partialUpdatedAlertSeverity, getPersistedAlertSeverity(partialUpdatedAlertSeverity));
    }

    @Test
    @Transactional
    void patchNonExistingAlertSeverity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertSeverity.setId(longCount.incrementAndGet());

        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAlertSeverityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, alertSeverityDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(alertSeverityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAlertSeverity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertSeverity.setId(longCount.incrementAndGet());

        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertSeverityMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(alertSeverityDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAlertSeverity() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertSeverity.setId(longCount.incrementAndGet());

        // Create the AlertSeverity
        AlertSeverityDTO alertSeverityDTO = alertSeverityMapper.toDto(alertSeverity);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertSeverityMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(alertSeverityDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AlertSeverity in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAlertSeverity() throws Exception {
        // Initialize the database
        insertedAlertSeverity = alertSeverityRepository.saveAndFlush(alertSeverity);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the alertSeverity
        restAlertSeverityMockMvc
            .perform(delete(ENTITY_API_URL_ID, alertSeverity.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return alertSeverityRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected AlertSeverity getPersistedAlertSeverity(AlertSeverity alertSeverity) {
        return alertSeverityRepository.findById(alertSeverity.getId()).orElseThrow();
    }

    protected void assertPersistedAlertSeverityToMatchAllProperties(AlertSeverity expectedAlertSeverity) {
        assertAlertSeverityAllPropertiesEquals(expectedAlertSeverity, getPersistedAlertSeverity(expectedAlertSeverity));
    }

    protected void assertPersistedAlertSeverityToMatchUpdatableProperties(AlertSeverity expectedAlertSeverity) {
        assertAlertSeverityAllUpdatablePropertiesEquals(expectedAlertSeverity, getPersistedAlertSeverity(expectedAlertSeverity));
    }
}
