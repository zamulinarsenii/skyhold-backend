package skyhold.dto.friends;

import lombok.Data;

@Data
public class FriendDto {
    private Long id;
    private String login;
    private String firstName;
    private String lastName;
}
