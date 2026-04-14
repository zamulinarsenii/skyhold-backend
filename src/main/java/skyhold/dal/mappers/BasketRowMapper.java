package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.model.Basket;

import java.sql.ResultSet;
import java.sql.SQLException;
@Component
public class BasketRowMapper implements RowMapper<Basket> {
    @Override
    public Basket mapRow(ResultSet rs, int rowNum) throws SQLException {
        Basket basket = new Basket();
        basket.setUserId(rs.getLong("users_id"));
        basket.setImageId(rs.getLong("image_id"));
        return basket;
    }
}
