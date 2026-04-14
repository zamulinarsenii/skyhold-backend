package skyhold.mapper;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import skyhold.dto.friends.FriendDto;
import skyhold.dto.user.NewUserRequest;
import skyhold.dto.user.UserDto;
import skyhold.dto.user.UserProfileResponse;
import skyhold.model.User;

import java.time.Instant;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class UserMapper {
    public static User mapToUser(NewUserRequest request) {
        User user = new User();
        user.setLogin(request.getLogin());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setPassword(request.getPassword());
        user.setEmail(request.getEmail());
        user.setRegistrationDate(Instant.now());
        System.out.println("Login from request: " + request.getLogin());
        return user;
    }

    public static UserDto mapToUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setLogin(user.getLogin());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        return dto;
    }

    public static FriendDto userToFriendDto(User user) {
        FriendDto dto = new FriendDto();
        dto.setId(user.getId());
        dto.setLogin(user.getLogin());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        return dto;
    }

    public static UserProfileResponse userToProfileResponse(User user, boolean areUsersFriends) {
        UserProfileResponse dto = new UserProfileResponse();
        dto.setId(user.getId());
        dto.setLogin(user.getLogin());
        dto.setFriend(areUsersFriends);
        return dto;
    }
}
