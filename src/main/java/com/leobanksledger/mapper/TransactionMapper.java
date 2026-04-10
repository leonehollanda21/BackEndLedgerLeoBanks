package com.leobanksledger.mapper;

import com.leobanksledger.domain.model.Transaction;
import com.leobanksledger.dto.response.TransactionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface TransactionMapper {

    TransactionResponse toResponse(Transaction transaction);
}
