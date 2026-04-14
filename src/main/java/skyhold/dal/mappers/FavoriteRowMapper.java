package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.model.Favorite;

import java.sql.ResultSet;
import java.sql.SQLException;
@Component
public class FavoriteRowMapper implements RowMapper<Favorite> {
    @Override
    public Favorite mapRow(ResultSet rs, int rowNum) throws SQLException {
        Favorite favorite = new Favorite();
        favorite.setUserId(rs.getLong("users_id"));
        favorite.setImageId(rs.getLong("image_id"));
        return favorite;
    }
}
