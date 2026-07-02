package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.CollectionRunAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.CollectionRun;
import com.mycompany.myapp.domain.enumeration.RunStatus;
import com.mycompany.myapp.repository.CollectionRunRepository;
import com.mycompany.myapp.service.CollectionRunService;
import com.mycompany.myapp.service.dto.CollectionRunDTO;
import com.mycompany.myapp.service.mapper.CollectionRunMapper;
import jakarta.persistence.EntityManager;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link CollectionRunResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class CollectionRunResourceIT {

    private static final String ENTITY_API_URL = "/api/collection-runs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CollectionRunRepository collectionRunRepository;

    @Mock
    private CollectionRunRepository collectionRunRepositoryMock;

    @Autowired
    private CollectionRunMapper collectionRunMapper;

    @Mock
    private CollectionRunService collectionRunServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCollectionRunMockMvc;

    private CollectionRun collectionRun;

    private CollectionRun insertedCollectionRun;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CollectionRun createEntity() {
        return new CollectionRun();
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CollectionRun createUpdatedEntity() {
        return new CollectionRun();
    }

    @BeforeEach
    void initTest() {
        collectionRun = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedCollectionRun != null) {
            collectionRunRepository.delete(insertedCollectionRun);
            insertedCollectionRun = null;
        }
    }

    @Test
    @Transactional
    void createCollectionRun() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);
        var returnedCollectionRunDTO = om.readValue(
            restCollectionRunMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(collectionRunDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CollectionRunDTO.class
        );

        // Validate the CollectionRun in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCollectionRun = collectionRunMapper.toEntity(returnedCollectionRunDTO);
        assertCollectionRunUpdatableFieldsEquals(returnedCollectionRun, getPersistedCollectionRun(returnedCollectionRun));

        insertedCollectionRun = returnedCollectionRun;
    }

    @Test
    @Transactional
    void createCollectionRunWithExistingId() throws Exception {
        // Create the CollectionRun with an existing ID
        collectionRun.setId(1L);
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCollectionRunMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(collectionRunDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllCollectionRuns() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        // Get all the collectionRunList
        restCollectionRunMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(collectionRun.getId().intValue())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCollectionRunsWithEagerRelationshipsIsEnabled() throws Exception {
        when(collectionRunServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCollectionRunMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(collectionRunServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCollectionRunsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(collectionRunServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCollectionRunMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(collectionRunRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCollectionRun() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        // Get the collectionRun
        restCollectionRunMockMvc
            .perform(get(ENTITY_API_URL_ID, collectionRun.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(collectionRun.getId().intValue()));
    }

    @Test
    @Transactional
    void getCollectionRunsByIdFiltering() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        Long id = collectionRun.getId();

        defaultCollectionRunFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCollectionRunFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCollectionRunFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCollectionRunsByStatusIsEqualToSomething() throws Exception {
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        defaultCollectionRunShouldBeFound("status.equals=" + collectionRun.getStatus());
        defaultCollectionRunShouldNotBeFound("status.equals=" + RunStatus.FAILED);
    }

    private void defaultCollectionRunFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCollectionRunShouldBeFound(shouldBeFound);
        defaultCollectionRunShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCollectionRunShouldBeFound(String filter) throws Exception {
        restCollectionRunMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(collectionRun.getId().intValue())));

        // Check, that the count call also returns 1
        restCollectionRunMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCollectionRunShouldNotBeFound(String filter) throws Exception {
        restCollectionRunMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCollectionRunMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCollectionRun() throws Exception {
        // Get the collectionRun
        restCollectionRunMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCollectionRun() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the collectionRun
        CollectionRun updatedCollectionRun = collectionRunRepository.findById(collectionRun.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCollectionRun are not directly saved in db
        em.detach(updatedCollectionRun);
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(updatedCollectionRun);

        restCollectionRunMockMvc
            .perform(
                put(ENTITY_API_URL_ID, collectionRunDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(collectionRunDTO))
            )
            .andExpect(status().isOk());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCollectionRunToMatchAllProperties(updatedCollectionRun);
    }

    @Test
    @Transactional
    void putNonExistingCollectionRun() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        collectionRun.setId(longCount.incrementAndGet());

        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCollectionRunMockMvc
            .perform(
                put(ENTITY_API_URL_ID, collectionRunDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(collectionRunDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCollectionRun() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        collectionRun.setId(longCount.incrementAndGet());

        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCollectionRunMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(collectionRunDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCollectionRun() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        collectionRun.setId(longCount.incrementAndGet());

        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCollectionRunMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(collectionRunDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCollectionRunWithPatch() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the collectionRun using partial update
        CollectionRun partialUpdatedCollectionRun = new CollectionRun();
        partialUpdatedCollectionRun.setId(collectionRun.getId());

        restCollectionRunMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCollectionRun.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCollectionRun))
            )
            .andExpect(status().isOk());

        // Validate the CollectionRun in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCollectionRunUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCollectionRun, collectionRun),
            getPersistedCollectionRun(collectionRun)
        );
    }

    @Test
    @Transactional
    void fullUpdateCollectionRunWithPatch() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the collectionRun using partial update
        CollectionRun partialUpdatedCollectionRun = new CollectionRun();
        partialUpdatedCollectionRun.setId(collectionRun.getId());

        restCollectionRunMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCollectionRun.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCollectionRun))
            )
            .andExpect(status().isOk());

        // Validate the CollectionRun in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCollectionRunUpdatableFieldsEquals(partialUpdatedCollectionRun, getPersistedCollectionRun(partialUpdatedCollectionRun));
    }

    @Test
    @Transactional
    void patchNonExistingCollectionRun() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        collectionRun.setId(longCount.incrementAndGet());

        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCollectionRunMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, collectionRunDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(collectionRunDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCollectionRun() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        collectionRun.setId(longCount.incrementAndGet());

        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCollectionRunMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(collectionRunDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCollectionRun() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        collectionRun.setId(longCount.incrementAndGet());

        // Create the CollectionRun
        CollectionRunDTO collectionRunDTO = collectionRunMapper.toDto(collectionRun);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCollectionRunMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(collectionRunDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CollectionRun in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCollectionRun() throws Exception {
        // Initialize the database
        insertedCollectionRun = collectionRunRepository.saveAndFlush(collectionRun);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the collectionRun
        restCollectionRunMockMvc
            .perform(delete(ENTITY_API_URL_ID, collectionRun.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return collectionRunRepository.count();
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

    protected CollectionRun getPersistedCollectionRun(CollectionRun collectionRun) {
        return collectionRunRepository.findById(collectionRun.getId()).orElseThrow();
    }

    protected void assertPersistedCollectionRunToMatchAllProperties(CollectionRun expectedCollectionRun) {
        assertCollectionRunAllPropertiesEquals(expectedCollectionRun, getPersistedCollectionRun(expectedCollectionRun));
    }

    protected void assertPersistedCollectionRunToMatchUpdatableProperties(CollectionRun expectedCollectionRun) {
        assertCollectionRunAllUpdatablePropertiesEquals(expectedCollectionRun, getPersistedCollectionRun(expectedCollectionRun));
    }
}
