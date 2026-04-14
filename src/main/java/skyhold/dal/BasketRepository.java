package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.model.Basket;

@Repository
public class BasketRepository extends BaseRepository<Basket> {
    private static final String INSERT_IMAGE_TO_BASKET_SQL =
            "INSERT INTO user_basket_images (users_id, image_id) VALUES (?, ?)";
    private static final String CHECK_IMAGES_BELONG_TO_USER_SQL =
            "SELECT COUNT(*) FROM images_storage WHERE id = ? AND users_id = ?";
    private static final String DELETE_IMAGE_FROM_BASKET_SQL =
            "DELETE FROM user_basket_images WHERE users_id = ? AND image_id = ?";

    public BasketRepository(JdbcTemplate jdbcTemplate, RowMapper<Basket> mapper) {
        super(jdbcTemplate, mapper);
    }

    public void addImageToBasket(Long userId, Long imageId) {
        jdbcTemplate.update(INSERT_IMAGE_TO_BASKET_SQL, userId, imageId);
    }

    public boolean doesImageBelongToUser(Long userId, Long imageId) {
        return exists(CHECK_IMAGES_BELONG_TO_USER_SQL, imageId, userId);
    }

    public boolean restoreImageById(Long userId, Long imageId) {
        return delete(DELETE_IMAGE_FROM_BASKET_SQL, userId, imageId);
    }

}
