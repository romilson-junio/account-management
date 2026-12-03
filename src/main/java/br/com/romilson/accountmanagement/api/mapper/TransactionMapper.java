package br.com.romilson.accountmanagement.api.mapper;

import br.com.romilson.accountmanagement.api.dto.response.StatementResponse;
import br.com.romilson.accountmanagement.api.dto.response.TransferResponse;
import br.com.romilson.accountmanagement.core.model.Transaction;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface TransactionMapper {

    TransferResponse toTransferResponse(Transaction transaction);

    @Mapping(target = "transactionId", source = "id")
    @Mapping(target = "type", expression = "java(transaction.type(accountId))")
    @Mapping(target = "accountTransactedWith", expression = "java(transaction.accountTransactedWith(accountId))")
    StatementResponse toStatementResponse(Transaction transaction, @Context Long accountId);
}
