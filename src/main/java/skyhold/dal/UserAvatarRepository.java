package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.model.Image;
import skyhold.model.UserAvatar;

import java.sql.Timestamp;
import java.util.Optional;

@Repository
public class UserAvatarRepository extends BaseRepository<UserAvatar> {

    private static final String INSERT_QUERY =
            "INSERT INTO user_avatars (user_id, file_path, original_name, uploaded_at) VALUES (?, ?, ?, ?) RETURNING id";
    private static final String FIND_BY_USER_ID_QUERY =
            "SELECT * FROM user_avatars WHERE user_id = ?";
    private static final String DELETE_BY_USER_ID_QUERY =
            "DELETE FROM user_avatars WHERE user_id = ?";
    private static final String UPDATE_QUERY =
            "UPDATE user_avatars SET file_path = ?, original_name = ?, uploaded_at = ? WHERE user_id = ?";

    public UserAvatarRepository(JdbcTemplate jdbc,RowMapper<UserAvatar> mapper) {
        super(jdbc, mapper);
    }

    public UserAvatar save(UserAvatar avatar) {
        avatar.onCreate();
        long id = insert(
                INSERT_QUERY,
                avatar.getUserId(),
                avatar.getFilePath(),
                avatar.getOriginalName(),
                Timestamp.valueOf(avatar.getUploadedAt())
        );
        avatar.setId(id);
        return avatar;
    }

    public UserAvatar update(UserAvatar avatar) {
        avatar.onCreate();
        update(
                UPDATE_QUERY,
                avatar.getFilePath(),
                avatar.getOriginalName(),
                Timestamp.valueOf(avatar.getUploadedAt()),
                avatar.getUserId()
        );
        return avatar;
    }

    public Optional<UserAvatar> findByUserId(Long userId) {
        return findOne(FIND_BY_USER_ID_QUERY, userId);
    }

    public void deleteByUserId(Long userId) {
        update(DELETE_BY_USER_ID_QUERY, userId);
    }
}