package br.com.romilson.accountmanagement.api.controller;

import br.com.romilson.accountmanagement.api.dto.request.TransferRequest;
import br.com.romilson.accountmanagement.api.dto.response.TransferResponse;
import br.com.romilson.accountmanagement.api.mapper.TransactionMapper;
import br.com.romilson.accountmanagement.core.model.Transaction;
import br.com.romilson.accountmanagement.core.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Transfers")
@RestController
@RequestMapping("/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;
    private final TransactionMapper transactionMapper;

    @Operation(summary = "Transfer money between two accounts")
    @ApiResponse(responseCode = "201", description = "Transfer completed")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @ApiResponse(responseCode = "422", description = "Insufficient balance or same account")
    @PostMapping
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        Transaction transaction = transferService.transfer(
                request.sourceAccountId(),
                request.targetAccountId(),
                request.amount());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionMapper.toTransferResponse(transaction));
    }
}
