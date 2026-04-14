package skyhold.dto.user;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String login;
    private String firstName;
    private String lastName;
    private String email;
    private String password;
}
