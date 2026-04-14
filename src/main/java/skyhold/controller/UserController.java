package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import skyhold.dto.user.LoginResponse;
import skyhold.dto.user.LoginUserRequest;
import skyhold.dto.user.NewUserRequest;
import skyhold.dto.user.UserProfileResponse;
import skyhold.service.UserService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;
    @PostMapping("/registration")
    @ResponseStatus(HttpStatus.CREATED)
    public LoginResponse createUser(@RequestBody NewUserRequest userRequest) {
        return userService.createUser(userRequest);
    }

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse loginUser(@RequestBody LoginUserRequest userRequest) {
        return userService.loginUser(userRequest);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse loginMe(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return userService.loginByToken(token);
    }
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public UserProfileResponse getUserById(@RequestHeader("Authorization") String authHeader, @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        return userService.getUserById(token, id);
    }
}
