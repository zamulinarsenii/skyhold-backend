package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.model.Image;
import skyhold.model.UserAvatar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

@Component
public class UserAvatarRowMapper implements RowMapper<UserAvatar>{
    @Override
    public UserAvatar mapRow(ResultSet resultSet, int rowNum) throws SQLException {
        UserAvatar avatar = new UserAvatar();
        avatar.setId(resultSet.getLong("id"));
        avatar.setUserId(resultSet.getLong("user_id"));
        avatar.setFilePath(resultSet.getString("file_path"));
        avatar.setOriginalName(resultSet.getString("original_name"));
        Timestamp ts = resultSet.getTimestamp("uploaded_at");
        if (ts != null) avatar.setUploadedAt(ts.toLocalDateTime());
        return avatar;
    }
}
