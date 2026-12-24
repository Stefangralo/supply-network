package com.supplynet.product.adapter.driving.web;

import com.supplynet.api.model.ProductFormatDto;
import com.supplynet.api.model.ProductFormatInputDto;
import com.supplynet.product.application.port.driving.ProductFormatCommand;
import com.supplynet.product.domain.ProductFormat;
import com.supplynet.product.mapping.GtinMapper;
import com.supplynet.shared.mapping.MappingConfig;
import java.util.List;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class, uses = GtinMapper.class)
interface ProductFormatWebMapper {

    ProductFormatDto toDto(ProductFormat productFormat);

    List<ProductFormatDto> toDtos(List<ProductFormat> productFormats);

    ProductFormatCommand toCommand(ProductFormatInputDto input);
}
