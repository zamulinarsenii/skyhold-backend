package skyhold.dal.mappers;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import skyhold.dto.friends.FriendDto;

import java.sql.ResultSet;
import java.sql.SQLException;
@Component
public class FriendsRowMapper implements RowMapper<FriendDto> {
    @Override
    public FriendDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        FriendDto friendDto = new FriendDto();
        friendDto.setId(rs.getLong("id"));
        friendDto.setLogin(rs.getString("login"));
        friendDto.setFirstName(rs.getString("first_name"));
        friendDto.setLastName(rs.getString("last_name"));
        return friendDto;
    }
}
