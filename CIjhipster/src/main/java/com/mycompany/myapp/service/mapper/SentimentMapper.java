package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.Sentiment;
import com.mycompany.myapp.service.dto.SentimentDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Sentiment} and its DTO {@link SentimentDTO}.
 */
@Mapper(componentModel = "spring")
public interface SentimentMapper extends EntityMapper<SentimentDTO, Sentiment> {}
