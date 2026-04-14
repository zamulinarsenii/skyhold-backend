package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.model.Image;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
@Component
public class ImageRowMapper implements RowMapper<Image> {
    @Override
    public Image mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        Image image = new Image();
        image.setId(resultSet.getLong("id"));
        image.setUserId(resultSet.getLong("users_id"));
        image.setFilePath(resultSet.getString("file_path"));
        image.setOriginalName(resultSet.getString("original_name"));
        Timestamp ts = resultSet.getTimestamp("created_at");
        if (ts != null) image.setCreatedAt(ts.toLocalDateTime());
        return image;
    }
}
