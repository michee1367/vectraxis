package com.vectraxis.core.adapter.in.web;

import com.vectraxis.common.error.ApiError;
import com.vectraxis.core.application.service.BalanceService;
import com.vectraxis.core.application.service.WalletService;
import com.vectraxis.core.domain.model.InsufficientFundsException;
import com.vectraxis.core.domain.model.TransactionLimitExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.UUID;

@RestControllerAdvice
public class WalletExceptionHandler {

    @ExceptionHandler(BalanceService.WalletNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(BalanceService.WalletNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiError(
                "WALLET_NOT_FOUND", ex.getMessage(), UUID.randomUUID(), Instant.now()));
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ApiError> handleInsufficientFunds(InsufficientFundsException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ApiError(
                "WALLET_INSUFFICIENT_FUNDS", ex.getMessage(), UUID.randomUUID(), Instant.now()));
    }

    @ExceptionHandler(BalanceService.WalletFrozenException.class)
    public ResponseEntity<ApiError> handleFrozen(BalanceService.WalletFrozenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiError(
                "ACCOUNT_FROZEN", ex.getMessage(), UUID.randomUUID(), Instant.now()));
    }

    @ExceptionHandler(WalletService.DuplicateWalletException.class)
    public ResponseEntity<ApiError> handleDuplicate(WalletService.DuplicateWalletException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError(
                "WALLET_DUPLICATE", ex.getMessage(), UUID.randomUUID(), Instant.now()));
    }

    @ExceptionHandler(TransactionLimitExceededException.class)
    public ResponseEntity<ApiError> handleLimitExceeded(TransactionLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(new ApiError(
                "TRANSACTION_LIMIT_EXCEEDED", ex.getMessage(), UUID.randomUUID(), Instant.now()));
    }
}
