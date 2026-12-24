package com.supplynet.supplier.adapter.driving.web;

import com.supplynet.api.model.SupplierDto;
import com.supplynet.api.model.SupplierInputDto;
import com.supplynet.api.model.SupplierPageDto;
import com.supplynet.shared.application.PageResult;
import com.supplynet.shared.mapping.MappingConfig;
import com.supplynet.supplier.application.port.driving.SupplierCommand;
import com.supplynet.supplier.domain.Supplier;
import org.mapstruct.Mapper;

@Mapper(config = MappingConfig.class)
interface SupplierWebMapper {

    SupplierDto toDto(Supplier supplier);

    SupplierPageDto toDto(PageResult<Supplier> page);

    SupplierCommand toCommand(SupplierInputDto input);
}
