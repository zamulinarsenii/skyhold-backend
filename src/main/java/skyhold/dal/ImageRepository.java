package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.model.Image;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

@Repository
public class ImageRepository extends BaseRepository<Image> {

    private static final String INSERT_SQL =
            "INSERT INTO images_storage (users_id, file_path, original_name, created_at) VALUES (?, ?, ?, ?) RETURNING id";
    private static final String FIND_BY_USER_ID_SQL =
            "SELECT * FROM images_storage WHERE users_id = ?";
    private static final String DELETE_BY_ID_SQL =
            "DELETE FROM images_storage WHERE id = ?";
    private static final String FIND_BY_USER_ID_PAGED_SQL =
            "SELECT i.id, i.users_id, i.file_path, i.original_name, i.created_at " +
                    "FROM images_storage i " +
                    "WHERE i.users_id = ? " +
                    "  AND NOT EXISTS (SELECT 1 FROM user_basket_images ubi " +
                    "                  WHERE ubi.image_id = i.id AND ubi.users_id = ?) " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";
    private static final String COUNT_BY_USER_ID_SQL =
            "SELECT COUNT(*) FROM images_storage i " +
                    "WHERE i.users_id = ? " +
                    "  AND NOT EXISTS (SELECT 1 FROM user_basket_images ubi " +
                    "                  WHERE ubi.image_id = i.id AND ubi.users_id = ?)";
    private static final String FIND_FAVORITE_BY_USER_ID_PAGED_SQL =
            "SELECT i.id, i.users_id, i.file_path, i.original_name, i.created_at " +
                    "FROM images_storage i " +
                    "JOIN user_favorite_images ufi ON ufi.image_id = i.id " +
                    "WHERE ufi.users_id = ? " +
                    "  AND NOT EXISTS (SELECT 1 FROM user_basket_images ubi " +
                    "                  WHERE ubi.image_id = i.id AND ubi.users_id = ?) " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";

    private static final String COUNT_FAVORITE_BY_USER_ID_SQL =
            "SELECT COUNT(*) FROM user_favorite_images ufi " +
                    "WHERE ufi.users_id = ? " +
                    "  AND NOT EXISTS (SELECT 1 FROM user_basket_images ubi " +
                    "                  WHERE ubi.image_id = ufi.image_id AND ubi.users_id = ?)";
    private static final String FIND_BASKET_BY_USER_ID_PAGED_SQL =
            "SELECT i.id, i.users_id, i.file_path, i.original_name, i.created_at " +
                    "FROM images_storage i " +
                    "JOIN user_basket_images ufi ON ufi.image_id = i.id " +
                    "WHERE ufi.users_id = ? " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";

    private static final String FIND_IMAGES_BY_ALBUM_ID_PAGINATED_SQL =
            "SELECT i.id, i.users_id, i.file_path, i.original_name, i.created_at " +
                    "FROM images_storage i " +
                    "JOIN album_images ahis ON ahis.image_id = i.id " +
                    "WHERE ahis.album_id = ? " +
                    "  AND NOT EXISTS (SELECT 1 FROM user_basket_images ubi " +
                    "                  WHERE ubi.image_id = i.id AND ubi.users_id = ?) " +
                    "ORDER BY i.created_at DESC " +
                    "LIMIT ? OFFSET ?";

    private static final String COUNT_IMAGES_BY_ALBUM_ID_SQL =
            "SELECT COUNT(*) FROM album_images ahis " +
                    "JOIN images_storage i ON i.id = ahis.image_id " +
                    "WHERE ahis.album_id = ? " +
                    "  AND NOT EXISTS (SELECT 1 FROM user_basket_images ubi " +
                    "                  WHERE ubi.image_id = i.id AND ubi.users_id = ?)";
    private static final String COUNT_BASKET_BY_USER_ID_SQL =
            "SELECT COUNT(*) FROM user_basket_images WHERE users_id = ?";
    private static final String FIND_BY_ID_SQL = "SELECT * FROM images_storage WHERE id = ?";

    public ImageRepository(JdbcTemplate jdbcTemplate, RowMapper<Image> mapper) {
        super(jdbcTemplate, mapper);
    }

    public List<Image> findByUserIdPaginated(Long userId, int limit, int offset) {
        return findMany(FIND_BY_USER_ID_PAGED_SQL, userId, userId, limit, offset);
    }

    public List<Image> findFavoriteByUserIdPaginated(Long userId, int limit, int offset) {
        return findMany(FIND_FAVORITE_BY_USER_ID_PAGED_SQL, userId, userId, limit, offset);
    }

    public int countFavoriteByUserId(Long userId) {
        return count(COUNT_FAVORITE_BY_USER_ID_SQL, userId, userId);
    }

    public List<Image> findBasketByUserIdPaginated(Long userId, int limit, int offset) {
        return findMany(FIND_BASKET_BY_USER_ID_PAGED_SQL, userId, limit, offset);
    }

    public int countBasketByUserId(Long userId) {
        return count(COUNT_BASKET_BY_USER_ID_SQL, userId);
    }

    public int countByUserId(Long userId) {
        return count(COUNT_BY_USER_ID_SQL, userId, userId);
    }

    public Optional<Image> findById(Long id) {
        return findOne(FIND_BY_ID_SQL, id);
    }

    public Image save(Image image) {
        image.onCreate();
        Long id = insert(
                INSERT_SQL,
                image.getUserId(),
                image.getFilePath(),
                image.getOriginalName(),
                Timestamp.valueOf(image.getCreatedAt())
        );
        image.setId(id);
        return image;
    }

    public List<Image> findByUserId(Long userId) {
        return findMany(FIND_BY_USER_ID_SQL, userId);
    }

    public void deleteById(Long id) {
        update(DELETE_BY_ID_SQL, id);
    }

    public List<Image> findImagesByAlbumIdPaginated(Long albumId, Long viewerId, int limit, int offset) {
        return findMany(FIND_IMAGES_BY_ALBUM_ID_PAGINATED_SQL, albumId, viewerId, limit, offset);
    }

    public int countImagesByAlbumId(Long albumId, Long viewerId) {
        return count(COUNT_IMAGES_BY_ALBUM_ID_SQL, albumId, viewerId);
    }
}