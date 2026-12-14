package finance_tracker.service;

import finance_tracker.dto.TransactionCreateDto;
import finance_tracker.dto.TransactionResponseDto;
import finance_tracker.dto.UserSummaryDto;
import finance_tracker.entity.Category;
import finance_tracker.entity.Transaction;
import finance_tracker.entity.TransactionType;
import finance_tracker.entity.User;
import finance_tracker.repository.CategoryRepository;
import finance_tracker.repository.TransactionRepository;
import finance_tracker.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              UserRepository userRepository,
                              CategoryRepository categoryRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional
    public TransactionResponseDto createTransaction(TransactionCreateDto dto) {
        if(dto.getAmount() == null || dto.getAmount().compareTo(BigDecimal.ZERO) <=0) {
    throw new IllegalArgumentException("Сумма операции должна быть больше нуля");
        }

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));

        if(category.getType() == TransactionType.EXPENSE) {
            if(user.getBalance().compareTo(dto.getAmount()) < 0) {
                throw new IllegalArgumentException("Недостаточно средств на балансе");
            }
            user.setBalance(user.getBalance().subtract(dto.getAmount()));
        } else {
            user.setBalance(user.getBalance().add(dto.getAmount()));
        }

        userRepository.save(user);

        Transaction transaction = new Transaction();
        transaction.setAmount(dto.getAmount());
        transaction.setDescription(dto.getDescription());
        transaction.setCreatedAt(LocalDateTime.now());
        transaction.setUser(user);
        transaction.setCategory(category);

        Transaction saved = transactionRepository.save(transaction);
        return mapToDto(saved);
    }

    @Transactional(readOnly = true)
    public List<TransactionResponseDto> getUserTransactions(Long userId) {
        if(!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("Пользователь не найден");
        }
        List<Transaction> transactions = transactionRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        List<TransactionResponseDto> result = new ArrayList<>();
        for (int i = 0; i < transactions.size(); i++) {
            result.add(mapToDto(transactions.get(i)));
        }
        return result;
    }

    private TransactionResponseDto mapToDto(Transaction transaction) {
        TransactionResponseDto dto = new TransactionResponseDto();
        dto.setId(transaction.getId());
        dto.setAmount(transaction.getAmount());
        dto.setDescription(transaction.getDescription());
        dto.setCreatedAt(transaction.getCreatedAt());
        dto.setCategoryName(transaction.getCategory().getName());
        dto.setType(transaction.getCategory().getType());
        dto.setCurrentBalance(transaction.getUser().getBalance());
        return dto;
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getUserSummary(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

        List<Transaction> transactions = transactionRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (int i = 0; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            if(t.getCategory().getType() == TransactionType.INCOME) {
                totalIncome = totalIncome.add(t.getAmount());
            } else {
                totalExpense = totalExpense.add(t.getAmount());
            }
        }

        UserSummaryDto summary = new UserSummaryDto();
        summary.setUserId(user.getId());
        summary.setUserName(user.getName());
        summary.setTotalIncome(totalIncome);
        summary.setTotalExpense(totalExpense);
        summary.setCurrentBalance(user.getBalance());
        return summary;
    }
}
