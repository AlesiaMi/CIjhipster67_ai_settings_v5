package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.AlertSeverity;
import com.mycompany.myapp.service.dto.AlertSeverityDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link AlertSeverity} and its DTO {@link AlertSeverityDTO}.
 */
@Mapper(componentModel = "spring")
public interface AlertSeverityMapper extends EntityMapper<AlertSeverityDTO, AlertSeverity> {}
