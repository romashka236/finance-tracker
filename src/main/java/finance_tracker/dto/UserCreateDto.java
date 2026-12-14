package finance_tracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public class UserCreateDto {
    @NotBlank(message = "Имя пользователя не может быть пустым")
    private String name;
    @NotBlank(message = "Email обязателен")
    @Email(message = "Неккоректный формат email")
    private String email;
    @PositiveOrZero(message = "Начальный баланс не моджет быть отрицательным")
    private BigDecimal initialBalance;

    public UserCreateDto() {}

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setInitialBalance(BigDecimal initialBalance) {
        this.initialBalance = initialBalance;
    }
}
