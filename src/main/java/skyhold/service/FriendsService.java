package skyhold.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import skyhold.dal.FriendsRepository;
import skyhold.dto.friends.FriendDto;
import skyhold.exeption.DuplicatedDataException;
import skyhold.mapper.UserMapper;
import skyhold.model.User;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FriendsService {
    private final UserService userService;
    private final FriendsRepository friendsRepository;

    @Transactional
    public List<FriendDto> getFriends(String token) {
        User user = userService.findByToken(token);
        return friendsRepository.getFriends(user.getId());
    }

    @Transactional
    public FriendDto createFriend(String token, Long friendId) {
        User user = userService.findByToken(token);
        if (user.getId().equals(friendId)) {
            throw new DuplicatedDataException("Нельзя отправить запрос себе");
        }
        User friend = userService.findById(friendId);
        friendsRepository.createFriend(user.getId(), friend.getId());
        return UserMapper.userToFriendDto(friend);
    }

    @Transactional
    public List<FriendDto> getRequestsToFriends(String token) {
        User user = userService.findByToken(token);
        return friendsRepository.findRequestToFriends(user.getId());
    }

    @Transactional
    public List<FriendDto> findNewFriends(String token, String userLogin) {
        User user = userService.findByToken(token);
        return friendsRepository.findNewFriends(user.getId(), userLogin);
    }

    @Transactional
    public FriendDto acceptNewFriends(String token, Long friendId) {
        User user = userService.findByToken(token);
        User friend  = userService.findById(friendId);

        if (user.getId().equals(friendId)) {
            throw new DuplicatedDataException("Нельзя подтвердить дружбу самому себе");
        }

        friendsRepository.acceptNewFriends(user.getId(), friend.getId());
        return UserMapper.userToFriendDto(friend);
    }

    @Transactional
    public FriendDto declineNewFriend(String token, Long friendId) {
        User user = userService.findByToken(token);
        if (user.getId().equals(friendId)) {
            throw new DuplicatedDataException("Нельзя отклонить дружбу самому себе");
        }
        User friend  = userService.findById(friendId);
        friendsRepository.declineNewFriend(user.getId(), friend.getId());
        return UserMapper.userToFriendDto(friend);
    }

    @Transactional
    public boolean areUsersFriends(Long userId, Long friendId) {
        if (userId.equals(friendId)) return false;
        return friendsRepository.areUsersFriends(userId, friendId);
    }
}
