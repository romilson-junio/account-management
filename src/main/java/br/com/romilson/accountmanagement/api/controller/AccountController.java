package br.com.romilson.accountmanagement.api.controller;

import br.com.romilson.accountmanagement.api.dto.request.AccountRequest;
import br.com.romilson.accountmanagement.api.dto.response.AccountResponse;
import br.com.romilson.accountmanagement.api.pagination.PageResponse;
import br.com.romilson.accountmanagement.api.dto.response.StatementResponse;
import br.com.romilson.accountmanagement.api.mapper.AccountMapper;
import br.com.romilson.accountmanagement.api.mapper.TransactionMapper;
import br.com.romilson.accountmanagement.core.model.Account;
import br.com.romilson.accountmanagement.core.service.AccountService;
import br.com.romilson.accountmanagement.core.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@Tag(name = "Accounts")
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final StatementService statementService;
    private final AccountMapper accountMapper;
    private final TransactionMapper transactionMapper;

    @Operation(summary = "Create an account")
    @ApiResponse(responseCode = "201", description = "Account created")
    @ApiResponse(responseCode = "400", description = "Invalid request")
    @ApiResponse(responseCode = "422", description = "Document already registered")
    @PostMapping
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest request) {
        Account account = accountService.create(accountMapper.toCommand(request));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(account.getId())
                .toUri();
        return ResponseEntity.created(location)
                .body(accountMapper.toResponse(account));
    }

    @Operation(summary = "Find an account by id")
    @ApiResponse(responseCode = "200", description = "Account found")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(
                accountMapper.toResponse(accountService.findById(id)));
    }

    @Operation(summary = "List accounts")
    @GetMapping
    public ResponseEntity<PageResponse<AccountResponse>> findAll(
            @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(
                PageResponse.from(accountService.findAll(pageable).map(accountMapper::toResponse)));
    }

    @Operation(summary = "List the transactions of an account")
    @ApiResponse(responseCode = "200", description = "Statement returned")
    @ApiResponse(responseCode = "404", description = "Account not found")
    @GetMapping("/{id}/transactions")
    public ResponseEntity<PageResponse<StatementResponse>> findTransactions(
            @PathVariable Long id,
            @ParameterObject @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(
                PageResponse.from(statementService.findByAccountId(id, pageable)
                        .map(transaction -> transactionMapper.toStatementResponse(transaction, id))));
    }
}
