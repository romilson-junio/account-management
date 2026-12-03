package br.com.romilson.accountmanagement.adapter.repository.mapper;

import br.com.romilson.accountmanagement.adapter.repository.entity.TransactionEntity;
import br.com.romilson.accountmanagement.core.model.Transaction;
import org.mapstruct.Mapper;

@Mapper
public interface TransactionEntityMapper {

    TransactionEntity toEntity(Transaction transaction);

    Transaction toModel(TransactionEntity entity);
}
