package com.supplynet.product.adapter.driving.web;

import com.supplynet.api.model.ProductDto;
import com.supplynet.api.model.ProductInputDto;
import com.supplynet.api.model.ProductPageDto;
import com.supplynet.product.application.port.driving.ProductCommand;
import com.supplynet.product.domain.Product;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.mapping.MappingConfig;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class)
interface ProductWebMapper {

    ProductDto toDto(Product product);

    ProductPageDto toDto(PageResult<Product> page);

    ProductCommand toCommand(ProductInputDto input);
}
