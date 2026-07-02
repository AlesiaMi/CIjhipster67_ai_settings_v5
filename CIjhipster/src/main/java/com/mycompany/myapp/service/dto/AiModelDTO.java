package com.mycompany.myapp.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.mycompany.myapp.domain.AiModel} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class AiModelDTO implements Serializable {

    private Long id;

    @NotNull
    private String provider;

    @NotNull
    private String modelName;

    @NotNull
    private Boolean isActive;

    private String apiKey;

    private String baseUrl;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof AiModelDTO)) {
            return false;
        }

        AiModelDTO aiModelDTO = (AiModelDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, aiModelDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "AiModelDTO{" +
            "id=" + getId() +
            ", provider='" + getProvider() + "'" +
            ", modelName='" + getModelName() + "'" +
            ", isActive='" + getIsActive() + "'" +
            ", apiKey='" + (getApiKey() == null || getApiKey().isBlank() ? "" : "********") + "'" +
            ", baseUrl='" + getBaseUrl() + "'" +
            "}";
    }
}
