package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AnalysisStatusAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AnalysisStatus;
import com.mycompany.myapp.repository.AnalysisStatusRepository;
import com.mycompany.myapp.service.dto.AnalysisStatusDTO;
import com.mycompany.myapp.service.mapper.AnalysisStatusMapper;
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
 * Integration tests for the {@link AnalysisStatusResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AnalysisStatusResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/analysis-statuses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AnalysisStatusRepository analysisStatusRepository;

    @Autowired
    private AnalysisStatusMapper analysisStatusMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAnalysisStatusMockMvc;

    private AnalysisStatus analysisStatus;

    private AnalysisStatus insertedAnalysisStatus;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AnalysisStatus createEntity() {
        return new AnalysisStatus().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AnalysisStatus createUpdatedEntity() {
        return new AnalysisStatus().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        analysisStatus = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAnalysisStatus != null) {
            analysisStatusRepository.delete(insertedAnalysisStatus);
            insertedAnalysisStatus = null;
        }
    }

    @Test
    @Transactional
    void createAnalysisStatus() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);
        var returnedAnalysisStatusDTO = om.readValue(
            restAnalysisStatusMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisStatusDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AnalysisStatusDTO.class
        );

        // Validate the AnalysisStatus in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAnalysisStatus = analysisStatusMapper.toEntity(returnedAnalysisStatusDTO);
        assertAnalysisStatusUpdatableFieldsEquals(returnedAnalysisStatus, getPersistedAnalysisStatus(returnedAnalysisStatus));

        insertedAnalysisStatus = returnedAnalysisStatus;
    }

    @Test
    @Transactional
    void createAnalysisStatusWithExistingId() throws Exception {
        // Create the AnalysisStatus with an existing ID
        analysisStatus.setId(1L);
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAnalysisStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisStatusDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        analysisStatus.setCode(null);

        // Create the AnalysisStatus, which fails.
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        restAnalysisStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisStatusDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        analysisStatus.setName(null);

        // Create the AnalysisStatus, which fails.
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        restAnalysisStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisStatusDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAnalysisStatuses() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList
        restAnalysisStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(analysisStatus.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getAnalysisStatus() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get the analysisStatus
        restAnalysisStatusMockMvc
            .perform(get(ENTITY_API_URL_ID, analysisStatus.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(analysisStatus.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getAnalysisStatusesByIdFiltering() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        Long id = analysisStatus.getId();

        defaultAnalysisStatusFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAnalysisStatusFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAnalysisStatusFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where code equals to
        defaultAnalysisStatusFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where code in
        defaultAnalysisStatusFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where code is not null
        defaultAnalysisStatusFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where code contains
        defaultAnalysisStatusFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where code does not contain
        defaultAnalysisStatusFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where name equals to
        defaultAnalysisStatusFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where name in
        defaultAnalysisStatusFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where name is not null
        defaultAnalysisStatusFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where name contains
        defaultAnalysisStatusFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllAnalysisStatusesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        // Get all the analysisStatusList where name does not contain
        defaultAnalysisStatusFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultAnalysisStatusFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAnalysisStatusShouldBeFound(shouldBeFound);
        defaultAnalysisStatusShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAnalysisStatusShouldBeFound(String filter) throws Exception {
        restAnalysisStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(analysisStatus.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));

        // Check, that the count call also returns 1
        restAnalysisStatusMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAnalysisStatusShouldNotBeFound(String filter) throws Exception {
        restAnalysisStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAnalysisStatusMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAnalysisStatus() throws Exception {
        // Get the analysisStatus
        restAnalysisStatusMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAnalysisStatus() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the analysisStatus
        AnalysisStatus updatedAnalysisStatus = analysisStatusRepository.findById(analysisStatus.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAnalysisStatus are not directly saved in db
        em.detach(updatedAnalysisStatus);
        updatedAnalysisStatus.code(UPDATED_CODE).name(UPDATED_NAME);
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(updatedAnalysisStatus);

        restAnalysisStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, analysisStatusDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(analysisStatusDTO))
            )
            .andExpect(status().isOk());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAnalysisStatusToMatchAllProperties(updatedAnalysisStatus);
    }

    @Test
    @Transactional
    void putNonExistingAnalysisStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisStatus.setId(longCount.incrementAndGet());

        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAnalysisStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, analysisStatusDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(analysisStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAnalysisStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisStatus.setId(longCount.incrementAndGet());

        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(analysisStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAnalysisStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisStatus.setId(longCount.incrementAndGet());

        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisStatusMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisStatusDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAnalysisStatusWithPatch() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the analysisStatus using partial update
        AnalysisStatus partialUpdatedAnalysisStatus = new AnalysisStatus();
        partialUpdatedAnalysisStatus.setId(analysisStatus.getId());

        partialUpdatedAnalysisStatus.name(UPDATED_NAME);

        restAnalysisStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAnalysisStatus.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAnalysisStatus))
            )
            .andExpect(status().isOk());

        // Validate the AnalysisStatus in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAnalysisStatusUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAnalysisStatus, analysisStatus),
            getPersistedAnalysisStatus(analysisStatus)
        );
    }

    @Test
    @Transactional
    void fullUpdateAnalysisStatusWithPatch() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the analysisStatus using partial update
        AnalysisStatus partialUpdatedAnalysisStatus = new AnalysisStatus();
        partialUpdatedAnalysisStatus.setId(analysisStatus.getId());

        partialUpdatedAnalysisStatus.code(UPDATED_CODE).name(UPDATED_NAME);

        restAnalysisStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAnalysisStatus.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAnalysisStatus))
            )
            .andExpect(status().isOk());

        // Validate the AnalysisStatus in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAnalysisStatusUpdatableFieldsEquals(partialUpdatedAnalysisStatus, getPersistedAnalysisStatus(partialUpdatedAnalysisStatus));
    }

    @Test
    @Transactional
    void patchNonExistingAnalysisStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisStatus.setId(longCount.incrementAndGet());

        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAnalysisStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, analysisStatusDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(analysisStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAnalysisStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisStatus.setId(longCount.incrementAndGet());

        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(analysisStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAnalysisStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisStatus.setId(longCount.incrementAndGet());

        // Create the AnalysisStatus
        AnalysisStatusDTO analysisStatusDTO = analysisStatusMapper.toDto(analysisStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisStatusMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(analysisStatusDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AnalysisStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAnalysisStatus() throws Exception {
        // Initialize the database
        insertedAnalysisStatus = analysisStatusRepository.saveAndFlush(analysisStatus);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the analysisStatus
        restAnalysisStatusMockMvc
            .perform(delete(ENTITY_API_URL_ID, analysisStatus.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return analysisStatusRepository.count();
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

    protected AnalysisStatus getPersistedAnalysisStatus(AnalysisStatus analysisStatus) {
        return analysisStatusRepository.findById(analysisStatus.getId()).orElseThrow();
    }

    protected void assertPersistedAnalysisStatusToMatchAllProperties(AnalysisStatus expectedAnalysisStatus) {
        assertAnalysisStatusAllPropertiesEquals(expectedAnalysisStatus, getPersistedAnalysisStatus(expectedAnalysisStatus));
    }

    protected void assertPersistedAnalysisStatusToMatchUpdatableProperties(AnalysisStatus expectedAnalysisStatus) {
        assertAnalysisStatusAllUpdatablePropertiesEquals(expectedAnalysisStatus, getPersistedAnalysisStatus(expectedAnalysisStatus));
    }
}
