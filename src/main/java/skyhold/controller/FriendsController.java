package skyhold.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import skyhold.dto.friends.FriendDto;
import skyhold.service.FriendsService;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/friends")
public class FriendsController {
    private final FriendsService friendsService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<FriendDto> getFriends(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return friendsService.getFriends(token);
    }

    @GetMapping("/requests")
    @ResponseStatus(HttpStatus.OK)
    public List<FriendDto> getRequestsToFriends(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return friendsService.getRequestsToFriends(token);
    }

    @PostMapping("/{id}")
    @ResponseStatus(HttpStatus.CREATED)
    public FriendDto createFriend(@RequestHeader("Authorization") String authHeader,
                                  @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        return friendsService.createFriend(token, id);
    }

    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public List<FriendDto> findNewFriends(@RequestHeader("Authorization") String authHeader,
                                          @RequestParam String userLogin) {
        String token = authHeader.replace("Bearer ", "");
        return friendsService.findNewFriends(token, userLogin);
    }

    @PostMapping("/accept/{id}")
    @ResponseStatus(HttpStatus.OK)
    public FriendDto acceptNewFriends(@RequestHeader("Authorization") String authHeader,
                                      @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        return friendsService.acceptNewFriends(token, id);
    }

    @DeleteMapping("/decline/{id}")
    @ResponseStatus(HttpStatus.OK)
    public FriendDto declineNewFriends(@RequestHeader("Authorization") String authHeader,
                                       @PathVariable Long id) {
        String token = authHeader.replace("Bearer ", "");
        return friendsService.declineNewFriend(token, id);
    }
}
