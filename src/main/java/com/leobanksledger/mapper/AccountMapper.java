package com.leobanksledger.mapper;

import com.leobanksledger.domain.model.Account;
import com.leobanksledger.dto.response.AccountResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AccountMapper {

    AccountResponse toResponse(Account account);
}
