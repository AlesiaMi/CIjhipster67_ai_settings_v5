package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.DataSourceTypeAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.DataSourceType;
import com.mycompany.myapp.repository.DataSourceTypeRepository;
import com.mycompany.myapp.service.dto.DataSourceTypeDTO;
import com.mycompany.myapp.service.mapper.DataSourceTypeMapper;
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
 * Integration tests for the {@link DataSourceTypeResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class DataSourceTypeResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/data-source-types";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DataSourceTypeRepository dataSourceTypeRepository;

    @Autowired
    private DataSourceTypeMapper dataSourceTypeMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restDataSourceTypeMockMvc;

    private DataSourceType dataSourceType;

    private DataSourceType insertedDataSourceType;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DataSourceType createEntity() {
        return new DataSourceType().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static DataSourceType createUpdatedEntity() {
        return new DataSourceType().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        dataSourceType = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedDataSourceType != null) {
            dataSourceTypeRepository.delete(insertedDataSourceType);
            insertedDataSourceType = null;
        }
    }

    @Test
    @Transactional
    void createDataSourceType() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);
        var returnedDataSourceTypeDTO = om.readValue(
            restDataSourceTypeMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dataSourceTypeDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DataSourceTypeDTO.class
        );

        // Validate the DataSourceType in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDataSourceType = dataSourceTypeMapper.toEntity(returnedDataSourceTypeDTO);
        assertDataSourceTypeUpdatableFieldsEquals(returnedDataSourceType, getPersistedDataSourceType(returnedDataSourceType));

        insertedDataSourceType = returnedDataSourceType;
    }

    @Test
    @Transactional
    void createDataSourceTypeWithExistingId() throws Exception {
        // Create the DataSourceType with an existing ID
        dataSourceType.setId(1L);
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDataSourceTypeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dataSourceTypeDTO)))
            .andExpect(status().isBadRequest());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        dataSourceType.setCode(null);

        // Create the DataSourceType, which fails.
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        restDataSourceTypeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dataSourceTypeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        dataSourceType.setName(null);

        // Create the DataSourceType, which fails.
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        restDataSourceTypeMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dataSourceTypeDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDataSourceTypes() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList
        restDataSourceTypeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(dataSourceType.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getDataSourceType() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get the dataSourceType
        restDataSourceTypeMockMvc
            .perform(get(ENTITY_API_URL_ID, dataSourceType.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(dataSourceType.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getDataSourceTypesByIdFiltering() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        Long id = dataSourceType.getId();

        defaultDataSourceTypeFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultDataSourceTypeFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultDataSourceTypeFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where code equals to
        defaultDataSourceTypeFiltering("code.equals=" + DEFAULT_CODE, "code.equals=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where code in
        defaultDataSourceTypeFiltering("code.in=" + DEFAULT_CODE + "," + UPDATED_CODE, "code.in=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where code is not null
        defaultDataSourceTypeFiltering("code.specified=true", "code.specified=false");
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where code contains
        defaultDataSourceTypeFiltering("code.contains=" + DEFAULT_CODE, "code.contains=" + UPDATED_CODE);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where code does not contain
        defaultDataSourceTypeFiltering("code.doesNotContain=" + UPDATED_CODE, "code.doesNotContain=" + DEFAULT_CODE);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where name equals to
        defaultDataSourceTypeFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where name in
        defaultDataSourceTypeFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where name is not null
        defaultDataSourceTypeFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where name contains
        defaultDataSourceTypeFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllDataSourceTypesByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        // Get all the dataSourceTypeList where name does not contain
        defaultDataSourceTypeFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    private void defaultDataSourceTypeFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultDataSourceTypeShouldBeFound(shouldBeFound);
        defaultDataSourceTypeShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultDataSourceTypeShouldBeFound(String filter) throws Exception {
        restDataSourceTypeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(dataSourceType.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));

        // Check, that the count call also returns 1
        restDataSourceTypeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultDataSourceTypeShouldNotBeFound(String filter) throws Exception {
        restDataSourceTypeMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restDataSourceTypeMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingDataSourceType() throws Exception {
        // Get the dataSourceType
        restDataSourceTypeMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDataSourceType() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dataSourceType
        DataSourceType updatedDataSourceType = dataSourceTypeRepository.findById(dataSourceType.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDataSourceType are not directly saved in db
        em.detach(updatedDataSourceType);
        updatedDataSourceType.code(UPDATED_CODE).name(UPDATED_NAME);
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(updatedDataSourceType);

        restDataSourceTypeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, dataSourceTypeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dataSourceTypeDTO))
            )
            .andExpect(status().isOk());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDataSourceTypeToMatchAllProperties(updatedDataSourceType);
    }

    @Test
    @Transactional
    void putNonExistingDataSourceType() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dataSourceType.setId(longCount.incrementAndGet());

        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDataSourceTypeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, dataSourceTypeDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dataSourceTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDataSourceType() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dataSourceType.setId(longCount.incrementAndGet());

        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDataSourceTypeMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(dataSourceTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDataSourceType() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dataSourceType.setId(longCount.incrementAndGet());

        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDataSourceTypeMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(dataSourceTypeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDataSourceTypeWithPatch() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dataSourceType using partial update
        DataSourceType partialUpdatedDataSourceType = new DataSourceType();
        partialUpdatedDataSourceType.setId(dataSourceType.getId());

        partialUpdatedDataSourceType.code(UPDATED_CODE).name(UPDATED_NAME);

        restDataSourceTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDataSourceType.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDataSourceType))
            )
            .andExpect(status().isOk());

        // Validate the DataSourceType in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDataSourceTypeUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDataSourceType, dataSourceType),
            getPersistedDataSourceType(dataSourceType)
        );
    }

    @Test
    @Transactional
    void fullUpdateDataSourceTypeWithPatch() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the dataSourceType using partial update
        DataSourceType partialUpdatedDataSourceType = new DataSourceType();
        partialUpdatedDataSourceType.setId(dataSourceType.getId());

        partialUpdatedDataSourceType.code(UPDATED_CODE).name(UPDATED_NAME);

        restDataSourceTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDataSourceType.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDataSourceType))
            )
            .andExpect(status().isOk());

        // Validate the DataSourceType in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDataSourceTypeUpdatableFieldsEquals(partialUpdatedDataSourceType, getPersistedDataSourceType(partialUpdatedDataSourceType));
    }

    @Test
    @Transactional
    void patchNonExistingDataSourceType() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dataSourceType.setId(longCount.incrementAndGet());

        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDataSourceTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, dataSourceTypeDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(dataSourceTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDataSourceType() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dataSourceType.setId(longCount.incrementAndGet());

        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDataSourceTypeMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(dataSourceTypeDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDataSourceType() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        dataSourceType.setId(longCount.incrementAndGet());

        // Create the DataSourceType
        DataSourceTypeDTO dataSourceTypeDTO = dataSourceTypeMapper.toDto(dataSourceType);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDataSourceTypeMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(dataSourceTypeDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the DataSourceType in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDataSourceType() throws Exception {
        // Initialize the database
        insertedDataSourceType = dataSourceTypeRepository.saveAndFlush(dataSourceType);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the dataSourceType
        restDataSourceTypeMockMvc
            .perform(delete(ENTITY_API_URL_ID, dataSourceType.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return dataSourceTypeRepository.count();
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

    protected DataSourceType getPersistedDataSourceType(DataSourceType dataSourceType) {
        return dataSourceTypeRepository.findById(dataSourceType.getId()).orElseThrow();
    }

    protected void assertPersistedDataSourceTypeToMatchAllProperties(DataSourceType expectedDataSourceType) {
        assertDataSourceTypeAllPropertiesEquals(expectedDataSourceType, getPersistedDataSourceType(expectedDataSourceType));
    }

    protected void assertPersistedDataSourceTypeToMatchUpdatableProperties(DataSourceType expectedDataSourceType) {
        assertDataSourceTypeAllUpdatablePropertiesEquals(expectedDataSourceType, getPersistedDataSourceType(expectedDataSourceType));
    }
}
