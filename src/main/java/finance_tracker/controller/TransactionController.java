package finance_tracker.controller;

import finance_tracker.dto.TransactionCreateDto;
import finance_tracker.dto.TransactionResponseDto;
import finance_tracker.dto.UserSummaryDto;
import finance_tracker.service.TransactionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDto createTransaction(@Valid @RequestBody TransactionCreateDto dto) {
        return transactionService.createTransaction(dto);
    }

    @GetMapping("/users/{userId}")
    public List<TransactionResponseDto> getUserTransactions(@PathVariable Long userId) {
        return transactionService.getUserTransactions(userId);
    }

    @GetMapping("/users/{userId}/summary")
    public UserSummaryDto getUserSummary(@PathVariable Long userId) {
        return transactionService.getUserSummary(userId);
    }
}
