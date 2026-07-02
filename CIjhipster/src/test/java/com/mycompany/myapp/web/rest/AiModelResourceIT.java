package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AiModelAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AiModel;
import com.mycompany.myapp.repository.AiModelRepository;
import com.mycompany.myapp.service.dto.AiModelDTO;
import com.mycompany.myapp.service.mapper.AiModelMapper;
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
 * Integration tests for the {@link AiModelResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AiModelResourceIT {

    private static final String DEFAULT_PROVIDER = "AAAAAAAAAA";
    private static final String UPDATED_PROVIDER = "BBBBBBBBBB";

    private static final String DEFAULT_MODEL_NAME = "AAAAAAAAAA";
    private static final String UPDATED_MODEL_NAME = "BBBBBBBBBB";

    private static final Boolean DEFAULT_IS_ACTIVE = false;
    private static final Boolean UPDATED_IS_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/ai-models";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AiModelRepository aiModelRepository;

    @Autowired
    private AiModelMapper aiModelMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAiModelMockMvc;

    private AiModel aiModel;

    private AiModel insertedAiModel;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AiModel createEntity() {
        return new AiModel().provider(DEFAULT_PROVIDER).modelName(DEFAULT_MODEL_NAME).isActive(DEFAULT_IS_ACTIVE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AiModel createUpdatedEntity() {
        return new AiModel().provider(UPDATED_PROVIDER).modelName(UPDATED_MODEL_NAME).isActive(UPDATED_IS_ACTIVE);
    }

    @BeforeEach
    void initTest() {
        aiModel = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedAiModel != null) {
            aiModelRepository.delete(insertedAiModel);
            insertedAiModel = null;
        }
    }

    @Test
    @Transactional
    void createAiModel() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);
        var returnedAiModelDTO = om.readValue(
            restAiModelMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AiModelDTO.class
        );

        // Validate the AiModel in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAiModel = aiModelMapper.toEntity(returnedAiModelDTO);
        assertAiModelUpdatableFieldsEquals(returnedAiModel, getPersistedAiModel(returnedAiModel));

        insertedAiModel = returnedAiModel;
    }

    @Test
    @Transactional
    void createAiModelWithExistingId() throws Exception {
        // Create the AiModel with an existing ID
        aiModel.setId(1L);
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAiModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkProviderIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        aiModel.setProvider(null);

        // Create the AiModel, which fails.
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        restAiModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkModelNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        aiModel.setModelName(null);

        // Create the AiModel, which fails.
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        restAiModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkIsActiveIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        aiModel.setIsActive(null);

        // Create the AiModel, which fails.
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        restAiModelMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllAiModels() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList
        restAiModelMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(aiModel.getId().intValue())))
            .andExpect(jsonPath("$.[*].provider").value(hasItem(DEFAULT_PROVIDER)))
            .andExpect(jsonPath("$.[*].modelName").value(hasItem(DEFAULT_MODEL_NAME)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)));
    }

    @Test
    @Transactional
    void getAiModel() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get the aiModel
        restAiModelMockMvc
            .perform(get(ENTITY_API_URL_ID, aiModel.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(aiModel.getId().intValue()))
            .andExpect(jsonPath("$.provider").value(DEFAULT_PROVIDER))
            .andExpect(jsonPath("$.modelName").value(DEFAULT_MODEL_NAME))
            .andExpect(jsonPath("$.isActive").value(DEFAULT_IS_ACTIVE));
    }

    @Test
    @Transactional
    void getAiModelsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        Long id = aiModel.getId();

        defaultAiModelFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAiModelFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAiModelFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAiModelsByProviderIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where provider equals to
        defaultAiModelFiltering("provider.equals=" + DEFAULT_PROVIDER, "provider.equals=" + UPDATED_PROVIDER);
    }

    @Test
    @Transactional
    void getAllAiModelsByProviderIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where provider in
        defaultAiModelFiltering("provider.in=" + DEFAULT_PROVIDER + "," + UPDATED_PROVIDER, "provider.in=" + UPDATED_PROVIDER);
    }

    @Test
    @Transactional
    void getAllAiModelsByProviderIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where provider is not null
        defaultAiModelFiltering("provider.specified=true", "provider.specified=false");
    }

    @Test
    @Transactional
    void getAllAiModelsByProviderContainsSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where provider contains
        defaultAiModelFiltering("provider.contains=" + DEFAULT_PROVIDER, "provider.contains=" + UPDATED_PROVIDER);
    }

    @Test
    @Transactional
    void getAllAiModelsByProviderNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where provider does not contain
        defaultAiModelFiltering("provider.doesNotContain=" + UPDATED_PROVIDER, "provider.doesNotContain=" + DEFAULT_PROVIDER);
    }

    @Test
    @Transactional
    void getAllAiModelsByModelNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where modelName equals to
        defaultAiModelFiltering("modelName.equals=" + DEFAULT_MODEL_NAME, "modelName.equals=" + UPDATED_MODEL_NAME);
    }

    @Test
    @Transactional
    void getAllAiModelsByModelNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where modelName in
        defaultAiModelFiltering("modelName.in=" + DEFAULT_MODEL_NAME + "," + UPDATED_MODEL_NAME, "modelName.in=" + UPDATED_MODEL_NAME);
    }

    @Test
    @Transactional
    void getAllAiModelsByModelNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where modelName is not null
        defaultAiModelFiltering("modelName.specified=true", "modelName.specified=false");
    }

    @Test
    @Transactional
    void getAllAiModelsByModelNameContainsSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where modelName contains
        defaultAiModelFiltering("modelName.contains=" + DEFAULT_MODEL_NAME, "modelName.contains=" + UPDATED_MODEL_NAME);
    }

    @Test
    @Transactional
    void getAllAiModelsByModelNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where modelName does not contain
        defaultAiModelFiltering("modelName.doesNotContain=" + UPDATED_MODEL_NAME, "modelName.doesNotContain=" + DEFAULT_MODEL_NAME);
    }

    @Test
    @Transactional
    void getAllAiModelsByIsActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where isActive equals to
        defaultAiModelFiltering("isActive.equals=" + DEFAULT_IS_ACTIVE, "isActive.equals=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllAiModelsByIsActiveIsInShouldWork() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where isActive in
        defaultAiModelFiltering("isActive.in=" + DEFAULT_IS_ACTIVE + "," + UPDATED_IS_ACTIVE, "isActive.in=" + UPDATED_IS_ACTIVE);
    }

    @Test
    @Transactional
    void getAllAiModelsByIsActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        // Get all the aiModelList where isActive is not null
        defaultAiModelFiltering("isActive.specified=true", "isActive.specified=false");
    }

    private void defaultAiModelFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAiModelShouldBeFound(shouldBeFound);
        defaultAiModelShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAiModelShouldBeFound(String filter) throws Exception {
        restAiModelMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(aiModel.getId().intValue())))
            .andExpect(jsonPath("$.[*].provider").value(hasItem(DEFAULT_PROVIDER)))
            .andExpect(jsonPath("$.[*].modelName").value(hasItem(DEFAULT_MODEL_NAME)))
            .andExpect(jsonPath("$.[*].isActive").value(hasItem(DEFAULT_IS_ACTIVE)));

        // Check, that the count call also returns 1
        restAiModelMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAiModelShouldNotBeFound(String filter) throws Exception {
        restAiModelMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAiModelMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAiModel() throws Exception {
        // Get the aiModel
        restAiModelMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAiModel() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the aiModel
        AiModel updatedAiModel = aiModelRepository.findById(aiModel.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAiModel are not directly saved in db
        em.detach(updatedAiModel);
        updatedAiModel.provider(UPDATED_PROVIDER).modelName(UPDATED_MODEL_NAME).isActive(UPDATED_IS_ACTIVE);
        AiModelDTO aiModelDTO = aiModelMapper.toDto(updatedAiModel);

        restAiModelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, aiModelDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO))
            )
            .andExpect(status().isOk());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAiModelToMatchAllProperties(updatedAiModel);
    }

    @Test
    @Transactional
    void putNonExistingAiModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        aiModel.setId(longCount.incrementAndGet());

        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAiModelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, aiModelDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAiModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        aiModel.setId(longCount.incrementAndGet());

        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAiModelMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(aiModelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAiModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        aiModel.setId(longCount.incrementAndGet());

        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAiModelMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(aiModelDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAiModelWithPatch() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the aiModel using partial update
        AiModel partialUpdatedAiModel = new AiModel();
        partialUpdatedAiModel.setId(aiModel.getId());

        partialUpdatedAiModel.provider(UPDATED_PROVIDER);

        restAiModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAiModel.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAiModel))
            )
            .andExpect(status().isOk());

        // Validate the AiModel in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAiModelUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedAiModel, aiModel), getPersistedAiModel(aiModel));
    }

    @Test
    @Transactional
    void fullUpdateAiModelWithPatch() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the aiModel using partial update
        AiModel partialUpdatedAiModel = new AiModel();
        partialUpdatedAiModel.setId(aiModel.getId());

        partialUpdatedAiModel.provider(UPDATED_PROVIDER).modelName(UPDATED_MODEL_NAME).isActive(UPDATED_IS_ACTIVE);

        restAiModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAiModel.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAiModel))
            )
            .andExpect(status().isOk());

        // Validate the AiModel in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAiModelUpdatableFieldsEquals(partialUpdatedAiModel, getPersistedAiModel(partialUpdatedAiModel));
    }

    @Test
    @Transactional
    void patchNonExistingAiModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        aiModel.setId(longCount.incrementAndGet());

        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAiModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, aiModelDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(aiModelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAiModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        aiModel.setId(longCount.incrementAndGet());

        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAiModelMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(aiModelDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAiModel() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        aiModel.setId(longCount.incrementAndGet());

        // Create the AiModel
        AiModelDTO aiModelDTO = aiModelMapper.toDto(aiModel);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAiModelMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(aiModelDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AiModel in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAiModel() throws Exception {
        // Initialize the database
        insertedAiModel = aiModelRepository.saveAndFlush(aiModel);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the aiModel
        restAiModelMockMvc
            .perform(delete(ENTITY_API_URL_ID, aiModel.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return aiModelRepository.count();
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

    protected AiModel getPersistedAiModel(AiModel aiModel) {
        return aiModelRepository.findById(aiModel.getId()).orElseThrow();
    }

    protected void assertPersistedAiModelToMatchAllProperties(AiModel expectedAiModel) {
        assertAiModelAllPropertiesEquals(expectedAiModel, getPersistedAiModel(expectedAiModel));
    }

    protected void assertPersistedAiModelToMatchUpdatableProperties(AiModel expectedAiModel) {
        assertAiModelAllUpdatablePropertiesEquals(expectedAiModel, getPersistedAiModel(expectedAiModel));
    }
}
