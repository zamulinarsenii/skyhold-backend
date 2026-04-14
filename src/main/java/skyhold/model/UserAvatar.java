package skyhold.model;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;

@Data
public class UserAvatar {
    private Long id;
    private Long userId;
    private String filePath;
    private String originalName;
    private LocalDateTime uploadedAt;

    public  void onCreate() {
        uploadedAt = LocalDateTime.now();
    }
}
