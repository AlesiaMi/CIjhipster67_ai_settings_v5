package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.RunStatus;
import com.mycompany.myapp.service.dto.RunStatusDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link RunStatus} and its DTO {@link RunStatusDTO}.
 */
@Mapper(componentModel = "spring")
public interface RunStatusMapper extends EntityMapper<RunStatusDTO, RunStatus> {}
