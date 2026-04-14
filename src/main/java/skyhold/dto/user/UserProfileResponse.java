package skyhold.dto.user;

import lombok.Data;

@Data
public class UserProfileResponse {
    private Long id;
    private String login;
    private boolean friend = false;
}
