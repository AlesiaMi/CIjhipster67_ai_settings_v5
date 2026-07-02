package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.RunStatusAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.RunStatus;
import com.mycompany.myapp.repository.RunStatusRepository;
import com.mycompany.myapp.service.dto.RunStatusDTO;
import com.mycompany.myapp.service.mapper.RunStatusMapper;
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
 * Integration tests for the {@link RunStatusResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class RunStatusResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/run-statuses";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private RunStatusRepository runStatusRepository;

    @Autowired
    private RunStatusMapper runStatusMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRunStatusMockMvc;

    private RunStatus runStatus;

    private RunStatus insertedRunStatus;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RunStatus createEntity() {
        return new RunStatus().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RunStatus createUpdatedEntity() {
        return new RunStatus().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        runStatus = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedRunStatus != null) {
            runStatusRepository.delete(insertedRunStatus);
            insertedRunStatus = null;
        }
    }

    @Test
    @Transactional
    void createRunStatus() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);
        var returnedRunStatusDTO = om.readValue(
            restRunStatusMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(runStatusDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            RunStatusDTO.class
        );

        // Validate the RunStatus in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedRunStatus = runStatusMapper.toEntity(returnedRunStatusDTO);
        assertRunStatusUpdatableFieldsEquals(returnedRunStatus, getPersistedRunStatus(returnedRunStatus));

        insertedRunStatus = returnedRunStatus;
    }

    @Test
    @Transactional
    void createRunStatusWithExistingId() throws Exception {
        // Create the RunStatus with an existing ID
        runStatus.setId(1L);
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restRunStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(runStatusDTO)))
            .andExpect(status().isBadRequest());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        runStatus.setCode(null);

        // Create the RunStatus, which fails.
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        restRunStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(runStatusDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        runStatus.setName(null);

        // Create the RunStatus, which fails.
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        restRunStatusMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(runStatusDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllRunStatuses() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList
        restRunStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(runStatus.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getRunStatus() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get the runStatus
        restRunStatusMockMvc
            .perform(get(ENTITY_API_URL_ID, runStatus.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(runStatus.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getRunStatusesByIdFiltering() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        Long id = runStatus.getId();

        defaultRunStatusFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultRunStatusFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultRunStatusFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllRunStatusesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where code equals to
        defaultRunStatusFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllRunStatusesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where code in
        defaultRunStatusFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllRunStatusesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where code is not null
        defaultRunStatusFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllRunStatusesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where code contains
        defaultRunStatusFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllRunStatusesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where code does not contain
        defaultRunStatusFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllRunStatusesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where name equals to
        defaultRunStatusFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllRunStatusesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where name in
        defaultRunStatusFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllRunStatusesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where name is not null
        defaultRunStatusFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllRunStatusesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where name contains
        defaultRunStatusFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllRunStatusesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        // Get all the runStatusList where name does not contain
        defaultRunStatusFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultRunStatusFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultRunStatusShouldBeFound(shouldBeFound);
        defaultRunStatusShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultRunStatusShouldBeFound(String filter) throws Exception {
        restRunStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(runStatus.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));

        // Check, that the count call also returns 1
        restRunStatusMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultRunStatusShouldNotBeFound(String filter) throws Exception {
        restRunStatusMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restRunStatusMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingRunStatus() throws Exception {
        // Get the runStatus
        restRunStatusMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRunStatus() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the runStatus
        RunStatus updatedRunStatus = runStatusRepository.findById(runStatus.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedRunStatus are not directly saved in db
        em.detach(updatedRunStatus);
        updatedRunStatus.code(UPDATED_CODE).name(UPDATED_NAME);
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(updatedRunStatus);

        restRunStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, runStatusDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(runStatusDTO))
            )
            .andExpect(status().isOk());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedRunStatusToMatchAllProperties(updatedRunStatus);
    }

    @Test
    @Transactional
    void putNonExistingRunStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        runStatus.setId(longCount.incrementAndGet());

        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRunStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, runStatusDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(runStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchRunStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        runStatus.setId(longCount.incrementAndGet());

        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRunStatusMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(runStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRunStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        runStatus.setId(longCount.incrementAndGet());

        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRunStatusMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(runStatusDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateRunStatusWithPatch() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the runStatus using partial update
        RunStatus partialUpdatedRunStatus = new RunStatus();
        partialUpdatedRunStatus.setId(runStatus.getId());

        partialUpdatedRunStatus.code(UPDATED_CODE).name(UPDATED_NAME);

        restRunStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRunStatus.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRunStatus))
            )
            .andExpect(status().isOk());

        // Validate the RunStatus in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRunStatusUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedRunStatus, runStatus),
            getPersistedRunStatus(runStatus)
        );
    }

    @Test
    @Transactional
    void fullUpdateRunStatusWithPatch() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the runStatus using partial update
        RunStatus partialUpdatedRunStatus = new RunStatus();
        partialUpdatedRunStatus.setId(runStatus.getId());

        partialUpdatedRunStatus.code(UPDATED_CODE).name(UPDATED_NAME);

        restRunStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRunStatus.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRunStatus))
            )
            .andExpect(status().isOk());

        // Validate the RunStatus in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRunStatusUpdatableFieldsEquals(partialUpdatedRunStatus, getPersistedRunStatus(partialUpdatedRunStatus));
    }

    @Test
    @Transactional
    void patchNonExistingRunStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        runStatus.setId(longCount.incrementAndGet());

        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRunStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, runStatusDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(runStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRunStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        runStatus.setId(longCount.incrementAndGet());

        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRunStatusMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(runStatusDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRunStatus() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        runStatus.setId(longCount.incrementAndGet());

        // Create the RunStatus
        RunStatusDTO runStatusDTO = runStatusMapper.toDto(runStatus);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRunStatusMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(runStatusDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RunStatus in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteRunStatus() throws Exception {
        // Initialize the database
        insertedRunStatus = runStatusRepository.saveAndFlush(runStatus);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the runStatus
        restRunStatusMockMvc
            .perform(delete(ENTITY_API_URL_ID, runStatus.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return runStatusRepository.count();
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

    protected RunStatus getPersistedRunStatus(RunStatus runStatus) {
        return runStatusRepository.findById(runStatus.getId()).orElseThrow();
    }

    protected void assertPersistedRunStatusToMatchAllProperties(RunStatus expectedRunStatus) {
        assertRunStatusAllPropertiesEquals(expectedRunStatus, getPersistedRunStatus(expectedRunStatus));
    }

    protected void assertPersistedRunStatusToMatchUpdatableProperties(RunStatus expectedRunStatus) {
        assertRunStatusAllUpdatablePropertiesEquals(expectedRunStatus, getPersistedRunStatus(expectedRunStatus));
    }
}
