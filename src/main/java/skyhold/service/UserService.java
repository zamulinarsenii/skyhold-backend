package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import skyhold.dal.FriendsRepository;
import skyhold.dal.UserRepository;
import skyhold.dto.user.LoginResponse;
import skyhold.dto.user.LoginUserRequest;
import skyhold.dto.user.NewUserRequest;
import skyhold.dto.user.UserProfileResponse;
import skyhold.exeption.ConditionsNotMetException;
import skyhold.exeption.DuplicatedDataException;
import skyhold.exeption.NotFoundException;
import skyhold.exeption.UncorrectPassword;
import skyhold.mapper.UserMapper;
import skyhold.model.User;
import skyhold.security.JwtService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FriendsRepository friendsRepository;
    private final JwtService jwtService;

    public LoginResponse createUser(NewUserRequest request) {
        // проверки
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ConditionsNotMetException("Email должен быть указан");
        }
        if (request.getLogin() == null || request.getLogin().isBlank()) {
            throw new ConditionsNotMetException("Логин должен быть указан");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ConditionsNotMetException("Пароль должен быть указан");
        }

        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicatedDataException("Данный email уже используется");
        }

        User user = UserMapper.mapToUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user = userRepository.save(user);
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, UserMapper.mapToUserDto(user));
    }

    public LoginResponse loginUser(LoginUserRequest request) {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new ConditionsNotMetException("Email должен быть указан");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ConditionsNotMetException("Пароль должен быть указан");
        }

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new NotFoundException("Пользователь с данным email не найден"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UncorrectPassword("Неправильный пароль");
        }

        String token = jwtService.generateToken(user); // генерируем JWT
        return new LoginResponse(token, UserMapper.mapToUserDto(user));
    }

    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public UserProfileResponse getUserById(String token, Long profileId) {
        User user = findByToken(token);
        User profile = userRepository.findById(profileId).orElseThrow(() -> new NotFoundException("Пользователь c id = " + profileId + " не найден"));
        boolean areUsersFriends = friendsRepository.areUsersFriends(user.getId(), profile.getId());
        return UserMapper.userToProfileResponse(profile, areUsersFriends);
    }

    public User findById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new NotFoundException("Пользователь c id = " + id + " не найден"));
    }

    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    public User findByToken(String token) {
        String email = jwtService.getSubjectFromToken(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
        return user;
    }

    public LoginResponse loginByToken(String token) {
        String email = jwtService.getSubjectFromToken(token); // метод для извлечения email из JWT
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        return new LoginResponse(token, UserMapper.mapToUserDto(user)); // токен можно вернуть тот же
    }
}