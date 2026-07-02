package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.AiModel;
import com.mycompany.myapp.service.dto.AiModelDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AiModel} and its DTO {@link AiModelDTO}.
 */
@Mapper(componentModel = "spring")
public interface AiModelMapper extends EntityMapper<AiModelDTO, AiModel> {}
