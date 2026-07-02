package com.mycompany.myapp.web.rest;

import static com.mycompany.myapp.domain.SentimentAsserts.*;
import static com.mycompany.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.myapp.IntegrationTest;
import com.mycompany.myapp.domain.Sentiment;
import com.mycompany.myapp.repository.SentimentRepository;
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
 * Integration tests for the {@link SentimentResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = { "ROLE_ADMIN" })
class SentimentResourceIT {

    private static final String DEFAULT_CODE = "AAAAAAAAAA";
    private static final String UPDATED_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/sentiments";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static final Random random = new Random();
    private static final AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SentimentRepository sentimentRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSentimentMockMvc;

    private Sentiment sentiment;

    private Sentiment insertedSentiment;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Sentiment createEntity() {
        return new Sentiment().code(DEFAULT_CODE).name(DEFAULT_NAME);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Sentiment createUpdatedEntity() {
        return new Sentiment().code(UPDATED_CODE).name(UPDATED_NAME);
    }

    @BeforeEach
    void initTest() {
        sentiment = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSentiment != null) {
            sentimentRepository.delete(insertedSentiment);
            insertedSentiment = null;
        }
    }

    @Test
    @Transactional
    void createSentiment() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Sentiment
        var returnedSentiment = om.readValue(
            restSentimentMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sentiment)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            Sentiment.class
        );

        // Validate the Sentiment in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        assertSentimentUpdatableFieldsEquals(returnedSentiment, getPersistedSentiment(returnedSentiment));

        insertedSentiment = returnedSentiment;
    }

    @Test
    @Transactional
    void createSentimentWithExistingId() throws Exception {
        // Create the Sentiment with an existing ID
        sentiment.setId(1L);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSentimentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sentiment)))
            .andExpect(status().isBadRequest());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sentiment.setCode(null);

        // Create the Sentiment, which fails.

        restSentimentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sentiment)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        sentiment.setName(null);

        // Create the Sentiment, which fails.

        restSentimentMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sentiment)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSentiments() throws Exception {
        // Initialize the database
        insertedSentiment = sentimentRepository.saveAndFlush(sentiment);

        // Get all the sentimentList
        restSentimentMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(sentiment.getId().intValue())))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)));
    }

    @Test
    @Transactional
    void getSentiment() throws Exception {
        // Initialize the database
        insertedSentiment = sentimentRepository.saveAndFlush(sentiment);

        // Get the sentiment
        restSentimentMockMvc
            .perform(get(ENTITY_API_URL_ID, sentiment.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(sentiment.getId().intValue()))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME));
    }

    @Test
    @Transactional
    void getNonExistingSentiment() throws Exception {
        // Get the sentiment
        restSentimentMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSentiment() throws Exception {
        // Initialize the database
        insertedSentiment = sentimentRepository.saveAndFlush(sentiment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sentiment
        Sentiment updatedSentiment = sentimentRepository.findById(sentiment.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSentiment are not directly saved in db
        em.detach(updatedSentiment);
        updatedSentiment.code(UPDATED_CODE).name(UPDATED_NAME);

        restSentimentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, updatedSentiment.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(updatedSentiment))
            )
            .andExpect(status().isOk());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSentimentToMatchAllProperties(updatedSentiment);
    }

    @Test
    @Transactional
    void putNonExistingSentiment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sentiment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSentimentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, sentiment.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sentiment))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSentiment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sentiment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSentimentMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(sentiment))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSentiment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sentiment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSentimentMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(sentiment)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSentimentWithPatch() throws Exception {
        // Initialize the database
        insertedSentiment = sentimentRepository.saveAndFlush(sentiment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sentiment using partial update
        Sentiment partialUpdatedSentiment = new Sentiment();
        partialUpdatedSentiment.setId(sentiment.getId());

        partialUpdatedSentiment.code(UPDATED_CODE).name(UPDATED_NAME);

        restSentimentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSentiment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSentiment))
            )
            .andExpect(status().isOk());

        // Validate the Sentiment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSentimentUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSentiment, sentiment),
            getPersistedSentiment(sentiment)
        );
    }

    @Test
    @Transactional
    void fullUpdateSentimentWithPatch() throws Exception {
        // Initialize the database
        insertedSentiment = sentimentRepository.saveAndFlush(sentiment);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the sentiment using partial update
        Sentiment partialUpdatedSentiment = new Sentiment();
        partialUpdatedSentiment.setId(sentiment.getId());

        partialUpdatedSentiment.code(UPDATED_CODE).name(UPDATED_NAME);

        restSentimentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSentiment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSentiment))
            )
            .andExpect(status().isOk());

        // Validate the Sentiment in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSentimentUpdatableFieldsEquals(partialUpdatedSentiment, getPersistedSentiment(partialUpdatedSentiment));
    }

    @Test
    @Transactional
    void patchNonExistingSentiment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sentiment.setId(longCount.incrementAndGet());

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSentimentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, sentiment.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(sentiment))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSentiment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sentiment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSentimentMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(sentiment))
            )
            .andExpect(status().isBadRequest());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSentiment() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        sentiment.setId(longCount.incrementAndGet());

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSentimentMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(sentiment)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Sentiment in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSentiment() throws Exception {
        // Initialize the database
        insertedSentiment = sentimentRepository.saveAndFlush(sentiment);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the sentiment
        restSentimentMockMvc
            .perform(delete(ENTITY_API_URL_ID, sentiment.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return sentimentRepository.count();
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

    protected Sentiment getPersistedSentiment(Sentiment sentiment) {
        return sentimentRepository.findById(sentiment.getId()).orElseThrow();
    }

    protected void assertPersistedSentimentToMatchAllProperties(Sentiment expectedSentiment) {
        assertSentimentAllPropertiesEquals(expectedSentiment, getPersistedSentiment(expectedSentiment));
    }

    protected void assertPersistedSentimentToMatchUpdatableProperties(Sentiment expectedSentiment) {
        assertSentimentAllUpdatablePropertiesEquals(expectedSentiment, getPersistedSentiment(expectedSentiment));
    }
}
