package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.model.Favorite;

@Repository
public class FavoriteRepository extends BaseRepository<Favorite> {
    private static final String INSERT_FAVORITE_SQL =
            "INSERT INTO user_favorite_images (users_id, image_id) VALUES (?, ?)";
    private static final String DELETE_FAVORITE_SQL =
            "DELETE FROM user_favorite_images WHERE users_id = ? AND image_id = ?";
    private static final String EXISTS_FAVORITE_SQL =
            "SELECT COUNT(*) FROM user_favorite_images WHERE users_id = ? AND image_id = ?";

    public FavoriteRepository(JdbcTemplate jdbcTemplate, RowMapper<Favorite> mapper) {
        super(jdbcTemplate, mapper);
    }

    public boolean isFavorite(Long userId, Long imageId) {
        return exists(EXISTS_FAVORITE_SQL, userId, imageId);
    }

    public void addFavorite(Long userId, Long imageId) {
        jdbcTemplate.update(INSERT_FAVORITE_SQL, userId, imageId);
    }

    public boolean removeFavorite(Long userId, Long imageId) {
        return delete(DELETE_FAVORITE_SQL, userId, imageId);
    }
}
