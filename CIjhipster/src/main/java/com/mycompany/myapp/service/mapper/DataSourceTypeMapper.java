package com.mycompany.myapp.service.mapper;

import com.mycompany.myapp.domain.DataSourceType;
import com.mycompany.myapp.service.dto.DataSourceTypeDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link DataSourceType} and its DTO {@link DataSourceTypeDTO}.
 */
@Mapper(componentModel = "spring")
public interface DataSourceTypeMapper extends EntityMapper<DataSourceTypeDTO, DataSourceType> {}
