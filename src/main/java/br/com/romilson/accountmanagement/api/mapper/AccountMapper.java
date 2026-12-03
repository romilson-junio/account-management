package br.com.romilson.accountmanagement.api.mapper;

import br.com.romilson.accountmanagement.api.dto.request.AccountRequest;
import br.com.romilson.accountmanagement.api.dto.response.AccountResponse;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.model.command.account.CreateAccountCommand;
import org.mapstruct.Mapper;

@Mapper
public interface AccountMapper {

    CreateAccountCommand toCommand(AccountRequest request);

    AccountResponse toResponse(Account account);
}
