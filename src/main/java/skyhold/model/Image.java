package skyhold.model;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class Image {
    private Long id;
    private Long userId;
    private String filePath;
    private String originalName;
    private LocalDateTime createdAt;

    public  void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
