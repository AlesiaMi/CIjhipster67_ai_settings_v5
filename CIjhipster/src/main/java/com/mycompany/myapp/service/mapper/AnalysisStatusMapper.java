package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.AnalysisStatus;
import com.mycompany.myapp.service.dto.AnalysisStatusDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AnalysisStatus} and its DTO {@link AnalysisStatusDTO}.
 */
@Mapper(componentModel = "spring")
public interface AnalysisStatusMapper extends EntityMapper<AnalysisStatusDTO, AnalysisStatus> {}
