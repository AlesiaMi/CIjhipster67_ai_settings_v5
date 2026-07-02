package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.AnalysisResultAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.AnalysisResult;
import com.mycompany.myapp.domain.NewsItem;
import com.mycompany.myapp.domain.enumeration.AnalysisStatus;
import com.mycompany.myapp.domain.enumeration.Sentiment;
import com.mycompany.myapp.repository.AnalysisResultRepository;
import com.mycompany.myapp.service.AnalysisResultService;
import com.mycompany.myapp.service.dto.AnalysisResultDTO;
import com.mycompany.myapp.service.mapper.AnalysisResultMapper;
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
 * Integration tests for the {@link AnalysisResultResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class AnalysisResultResourceIT {

    private static final String ENTITY_API_URL = "/api/analysis-results";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private AnalysisResultRepository analysisResultRepository;

    @Mock
    private AnalysisResultRepository analysisResultRepositoryMock;

    @Autowired
    private AnalysisResultMapper analysisResultMapper;

    @Mock
    private AnalysisResultService analysisResultServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restAnalysisResultMockMvc;

    private AnalysisResult analysisResult;

    private AnalysisResult insertedAnalysisResult;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AnalysisResult createEntity() {
        return new AnalysisResult().sentiment(Sentiment.NEUTRAL).status(AnalysisStatus.SUCCESS);
    }

    public static AnalysisResult createEntity(EntityManager em) {
        AnalysisResult analysisResult = createEntity();
        NewsItem newsItem;
        if (TestUtil.findAll(em, NewsItem.class).isEmpty()) {
            newsItem = NewsItemResourceIT.createEntity(em);
            em.persist(newsItem);
            em.flush();
        } else {
            newsItem = TestUtil.findAll(em, NewsItem.class).get(0);
        }
        analysisResult.setNewsItem(newsItem);
        return analysisResult;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static AnalysisResult createUpdatedEntity() {
        return new AnalysisResult().sentiment(Sentiment.POSITIVE).status(AnalysisStatus.PENDING);
    }

    public static AnalysisResult createUpdatedEntity(EntityManager em) {
        AnalysisResult analysisResult = createUpdatedEntity();
        NewsItem newsItem = NewsItemResourceIT.createUpdatedEntity(em);
        em.persist(newsItem);
        em.flush();
        analysisResult.setNewsItem(newsItem);
        return analysisResult;
    }

    @BeforeEach
    void initTest() {
        analysisResult = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedAnalysisResult != null) {
            analysisResultRepository.delete(insertedAnalysisResult);
            insertedAnalysisResult = null;
        }
    }

    @Test
    @Transactional
    void createAnalysisResult() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);
        var returnedAnalysisResultDTO = om.readValue(
            restAnalysisResultMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisResultDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AnalysisResultDTO.class
        );

        // Validate the AnalysisResult in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedAnalysisResult = analysisResultMapper.toEntity(returnedAnalysisResultDTO);
        assertAnalysisResultUpdatableFieldsEquals(returnedAnalysisResult, getPersistedAnalysisResult(returnedAnalysisResult));

        insertedAnalysisResult = returnedAnalysisResult;
    }

    @Test
    @Transactional
    void createAnalysisResultWithExistingId() throws Exception {
        // Create the AnalysisResult with an existing ID
        analysisResult.setId(1L);
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restAnalysisResultMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisResultDTO)))
            .andExpect(status().isBadRequest());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void getAllAnalysisResults() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        // Get all the analysisResultList
        restAnalysisResultMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(analysisResult.getId().intValue())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAnalysisResultsWithEagerRelationshipsIsEnabled() throws Exception {
        when(analysisResultServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAnalysisResultMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(analysisResultServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllAnalysisResultsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(analysisResultServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restAnalysisResultMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(analysisResultRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getAnalysisResult() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        // Get the analysisResult
        restAnalysisResultMockMvc
            .perform(get(ENTITY_API_URL_ID, analysisResult.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(analysisResult.getId().intValue()));
    }

    @Test
    @Transactional
    void getAnalysisResultsByIdFiltering() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        Long id = analysisResult.getId();

        defaultAnalysisResultFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultAnalysisResultFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultAnalysisResultFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllAnalysisResultsBySentimentIsEqualToSomething() throws Exception {
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        defaultAnalysisResultShouldBeFound("sentiment.equals=" + analysisResult.getSentiment());
        defaultAnalysisResultShouldNotBeFound("sentiment.equals=" + Sentiment.POSITIVE);
    }

    @Test
    @Transactional
    void getAllAnalysisResultsByStatusIsEqualToSomething() throws Exception {
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        defaultAnalysisResultShouldBeFound("status.equals=" + analysisResult.getStatus());
        defaultAnalysisResultShouldNotBeFound("status.equals=" + AnalysisStatus.FAILED);
    }

    private void defaultAnalysisResultFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultAnalysisResultShouldBeFound(shouldBeFound);
        defaultAnalysisResultShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultAnalysisResultShouldBeFound(String filter) throws Exception {
        restAnalysisResultMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(analysisResult.getId().intValue())));

        // Check, that the count call also returns 1
        restAnalysisResultMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultAnalysisResultShouldNotBeFound(String filter) throws Exception {
        restAnalysisResultMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restAnalysisResultMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingAnalysisResult() throws Exception {
        // Get the analysisResult
        restAnalysisResultMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingAnalysisResult() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the analysisResult
        AnalysisResult updatedAnalysisResult = analysisResultRepository.findById(analysisResult.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedAnalysisResult are not directly saved in db
        em.detach(updatedAnalysisResult);
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(updatedAnalysisResult);

        restAnalysisResultMockMvc
            .perform(
                put(ENTITY_API_URL_ID, analysisResultDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(analysisResultDTO))
            )
            .andExpect(status().isOk());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedAnalysisResultToMatchAllProperties(updatedAnalysisResult);
    }

    @Test
    @Transactional
    void putNonExistingAnalysisResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisResult.setId(longCount.incrementAndGet());

        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAnalysisResultMockMvc
            .perform(
                put(ENTITY_API_URL_ID, analysisResultDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(analysisResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchAnalysisResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisResult.setId(longCount.incrementAndGet());

        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisResultMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(analysisResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamAnalysisResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisResult.setId(longCount.incrementAndGet());

        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisResultMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(analysisResultDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateAnalysisResultWithPatch() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the analysisResult using partial update
        AnalysisResult partialUpdatedAnalysisResult = new AnalysisResult();
        partialUpdatedAnalysisResult.setId(analysisResult.getId());

        restAnalysisResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAnalysisResult.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAnalysisResult))
            )
            .andExpect(status().isOk());

        // Validate the AnalysisResult in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAnalysisResultUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedAnalysisResult, analysisResult),
            getPersistedAnalysisResult(analysisResult)
        );
    }

    @Test
    @Transactional
    void fullUpdateAnalysisResultWithPatch() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the analysisResult using partial update
        AnalysisResult partialUpdatedAnalysisResult = new AnalysisResult();
        partialUpdatedAnalysisResult.setId(analysisResult.getId());

        restAnalysisResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedAnalysisResult.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedAnalysisResult))
            )
            .andExpect(status().isOk());

        // Validate the AnalysisResult in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertAnalysisResultUpdatableFieldsEquals(partialUpdatedAnalysisResult, getPersistedAnalysisResult(partialUpdatedAnalysisResult));
    }

    @Test
    @Transactional
    void patchNonExistingAnalysisResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisResult.setId(longCount.incrementAndGet());

        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restAnalysisResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, analysisResultDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(analysisResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchAnalysisResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisResult.setId(longCount.incrementAndGet());

        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisResultMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(analysisResultDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamAnalysisResult() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        analysisResult.setId(longCount.incrementAndGet());

        // Create the AnalysisResult
        AnalysisResultDTO analysisResultDTO = analysisResultMapper.toDto(analysisResult);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restAnalysisResultMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(analysisResultDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the AnalysisResult in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteAnalysisResult() throws Exception {
        // Initialize the database
        insertedAnalysisResult = analysisResultRepository.saveAndFlush(analysisResult);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the analysisResult
        restAnalysisResultMockMvc
            .perform(delete(ENTITY_API_URL_ID, analysisResult.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return analysisResultRepository.count();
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

    protected AnalysisResult getPersistedAnalysisResult(AnalysisResult analysisResult) {
        return analysisResultRepository.findById(analysisResult.getId()).orElseThrow();
    }

    protected void assertPersistedAnalysisResultToMatchAllProperties(AnalysisResult expectedAnalysisResult) {
        assertAnalysisResultAllPropertiesEquals(expectedAnalysisResult, getPersistedAnalysisResult(expectedAnalysisResult));
    }

    protected void assertPersistedAnalysisResultToMatchUpdatableProperties(AnalysisResult expectedAnalysisResult) {
        assertAnalysisResultAllUpdatablePropertiesEquals(expectedAnalysisResult, getPersistedAnalysisResult(expectedAnalysisResult));
    }
}
