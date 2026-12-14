package finance_tracker.service;

import finance_tracker.dto.UserCreateDto;
import finance_tracker.dto.UserResponseDto;
import finance_tracker.entity.User;
import finance_tracker.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public UserResponseDto createUser(UserCreateDto dto) {
        if(userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());

        if(dto.getInitialBalance() != null) {
            user.setBalance(dto.getInitialBalance());
        } else {
            user.setBalance(BigDecimal.ZERO);
        }

        User savedUser = userRepository.save(user);
        return mapToDto(savedUser);
    }

    private UserResponseDto mapToDto(User user) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setBalance(user.getBalance());
        return dto;
    }

    public List<UserResponseDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        List<UserResponseDto> result = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            result.add(mapToDto(users.get(i)));
        }
        return result;
    }
}
