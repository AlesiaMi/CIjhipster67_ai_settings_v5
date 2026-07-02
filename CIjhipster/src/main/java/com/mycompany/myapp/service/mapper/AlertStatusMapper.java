package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.AlertStatus;
import com.mycompany.myapp.service.dto.AlertStatusDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AlertStatus} and its DTO {@link AlertStatusDTO}.
 */
@Mapper(componentModel = "spring")
public interface AlertStatusMapper extends EntityMapper<AlertStatusDTO, AlertStatus> {}
