package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AlertStatusAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AlertStatus;
import com.mycompany.myapp.repository.AlertStatusRepository;
import com.mycompany.myapp.service.dto.AlertStatusDTO;
import com.mycompany.myapp.service.mapper.AlertStatusMapper;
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
 * Integration tests for the {@link AlertStatusResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AlertStatusResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/alert-statuses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AlertStatusRepository alertStatusRepository;

    @Autowired
    private AlertStatusMapper alertStatusMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAlertStatusMockMvc;

    private AlertStatus alertStatus;

    private AlertStatus insertedAlertStatus;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlertStatus createEntity() {
        return new AlertStatus().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AlertStatus createUpdatedEntity() {
        return new AlertStatus().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        alertStatus = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAlertStatus != null) {
            alertStatusRepository.delete(insertedAlertStatus);
            insertedAlertStatus = null;
        }
    }

    @Test
    @Transactional
    void createAlertStatus() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);
        var returnedAlertStatusDTO = om.readValue(
            restAlertStatusMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertStatusDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AlertStatusDTO.class
        );

        // Validate the AlertStatus in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAlertStatus = alertStatusMapper.toEntity(returnedAlertStatusDTO);
        assertAlertStatusUpdatableFieldsEquals(returnedAlertStatus, getPersistedAlertStatus(returnedAlertStatus));

        insertedAlertStatus = returnedAlertStatus;
    }

    @Test
    @Transactional
    void createAlertStatusWithExistingId() throws Exception {
        // Create the AlertStatus with an existing ID
        alertStatus.setId(1L);
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAlertStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertStatusDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        alertStatus.setCode(null);

        // Create the AlertStatus, which fails.
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        restAlertStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertStatusDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        alertStatus.setName(null);

        // Create the AlertStatus, which fails.
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        restAlertStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertStatusDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAlertStatuses() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList
        restAlertStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(alertStatus.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getAlertStatus() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get the alertStatus
        restAlertStatusMockMvc
            .perform(get(ENTITY_API_URL_ID, alertStatus.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(alertStatus.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getAlertStatusesByIdFiltering() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        Long id = alertStatus.getId();

        defaultAlertStatusFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAlertStatusFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAlertStatusFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where code equals to
        defaultAlertStatusFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where code in
        defaultAlertStatusFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where code is not null
        defaultAlertStatusFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllAlertStatusesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where code contains
        defaultAlertStatusFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where code does not contain
        defaultAlertStatusFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where name equals to
        defaultAlertStatusFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where name in
        defaultAlertStatusFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where name is not null
        defaultAlertStatusFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAlertStatusesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where name contains
        defaultAlertStatusFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAlertStatusesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        // Get all the alertStatusList where name does not contain
        defaultAlertStatusFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultAlertStatusFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAlertStatusShouldBeFound(shouldBeFound);
        defaultAlertStatusShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAlertStatusShouldBeFound(String filter) throws Exception {
        restAlertStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(alertStatus.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));

        // Check, that the count call also returns 1
        restAlertStatusMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAlertStatusShouldNotBeFound(String filter) throws Exception {
        restAlertStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAlertStatusMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAlertStatus() throws Exception {
        // Get the alertStatus
        restAlertStatusMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAlertStatus() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the alertStatus
        AlertStatus updatedAlertStatus = alertStatusRepository.findById(alertStatus.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAlertStatus are not directly saved in db
        em.detach(updatedAlertStatus);
        updatedAlertStatus.code(UPDATED_CODE).name(UPDATED_NAME);
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(updatedAlertStatus);

        restAlertStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, alertStatusDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(alertStatusDTO))
            )
            .andExpect(status().isOk());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAlertStatusToMatchAllProperties(updatedAlertStatus);
    }

    @Test
    @Transactional
    void putNonExistingAlertStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertStatus.setId(longCount.incrementAndGet());

        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAlertStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, alertStatusDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(alertStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAlertStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertStatus.setId(longCount.incrementAndGet());

        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(alertStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAlertStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertStatus.setId(longCount.incrementAndGet());

        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertStatusMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(alertStatusDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAlertStatusWithPatch() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the alertStatus using partial update
        AlertStatus partialUpdatedAlertStatus = new AlertStatus();
        partialUpdatedAlertStatus.setId(alertStatus.getId());

        partialUpdatedAlertStatus.name(UPDATED_NAME);

        restAlertStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAlertStatus.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAlertStatus))
            )
            .andExpect(status().isOk());

        // Validate the AlertStatus in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAlertStatusUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAlertStatus, alertStatus),
            getPersistedAlertStatus(alertStatus)
        );
    }

    @Test
    @Transactional
    void fullUpdateAlertStatusWithPatch() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the alertStatus using partial update
        AlertStatus partialUpdatedAlertStatus = new AlertStatus();
        partialUpdatedAlertStatus.setId(alertStatus.getId());

        partialUpdatedAlertStatus.code(UPDATED_CODE).name(UPDATED_NAME);

        restAlertStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAlertStatus.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAlertStatus))
            )
            .andExpect(status().isOk());

        // Validate the AlertStatus in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAlertStatusUpdatableFieldsEquals(partialUpdatedAlertStatus, getPersistedAlertStatus(partialUpdatedAlertStatus));
    }

    @Test
    @Transactional
    void patchNonExistingAlertStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertStatus.setId(longCount.incrementAndGet());

        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAlertStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, alertStatusDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(alertStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAlertStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertStatus.setId(longCount.incrementAndGet());

        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(alertStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAlertStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        alertStatus.setId(longCount.incrementAndGet());

        // Create the AlertStatus
        AlertStatusDTO alertStatusDTO = alertStatusMapper.toDto(alertStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAlertStatusMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(alertStatusDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AlertStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAlertStatus() throws Exception {
        // Initialize the database
        insertedAlertStatus = alertStatusRepository.saveAndFlush(alertStatus);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the alertStatus
        restAlertStatusMockMvc
            .perform(delete(ENTITY_API_URL_ID, alertStatus.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return alertStatusRepository.count();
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

    protected AlertStatus getPersistedAlertStatus(AlertStatus alertStatus) {
        return alertStatusRepository.findById(alertStatus.getId()).orElseThrow();
    }

    protected void assertPersistedAlertStatusToMatchAllProperties(AlertStatus expectedAlertStatus) {
        assertAlertStatusAllPropertiesEquals(expectedAlertStatus, getPersistedAlertStatus(expectedAlertStatus));
    }

    protected void assertPersistedAlertStatusToMatchUpdatableProperties(AlertStatus expectedAlertStatus) {
        assertAlertStatusAllUpdatablePropertiesEquals(expectedAlertStatus, getPersistedAlertStatus(expectedAlertStatus));
    }
}
