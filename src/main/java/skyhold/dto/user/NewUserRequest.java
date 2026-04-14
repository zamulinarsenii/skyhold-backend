package skyhold.dto.user;

import lombok.Data;
import lombok.ToString;

@Data
public class NewUserRequest {
    private String login;
    private String firstName;
    private String lastName;
    private String email;
    @ToString.Exclude
    private String password;
}
