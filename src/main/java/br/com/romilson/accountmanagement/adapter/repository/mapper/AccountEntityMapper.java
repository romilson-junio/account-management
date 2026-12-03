package br.com.romilson.accountmanagement.adapter.repository.mapper;

import br.com.romilson.accountmanagement.adapter.repository.entity.AccountEntity;
import br.com.romilson.accountmanagement.core.model.Account;
import org.mapstruct.Mapper;

@Mapper
public interface AccountEntityMapper {

    AccountEntity toEntity(Account account);

    Account toModel(AccountEntity entity);
}
