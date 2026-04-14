package skyhold.dal;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import skyhold.dto.friends.FriendDto;

import java.util.List;

@Repository
public class FriendsRepository extends BaseRepository<FriendDto> {

    // Получение подтверждённых друзей
    private static final String FIND_FRIENDS_SQL =
            "SELECT u.id, u.login, u.first_name, u.last_name " +
                    "FROM friends f " +
                    "JOIN users u ON u.id = CASE " +
                    "    WHEN f.user_id = ? THEN f.friend_id " +
                    "    ELSE f.user_id " +
                    "END " +
                    "WHERE (f.user_id = ? OR f.friend_id = ?) " +
                    "  AND f.status = 'accepted' " +
                    "ORDER BY u.first_name, u.last_name";

    // Входящие заявки (пользователи, которые отправили запрос текущему пользователю)
    private static final String FIND_REQUEST_TO_FRIENDS_SQL =
            "SELECT u.id, u.login, u.first_name, u.last_name " +
                    "FROM friends f " +
                    "JOIN users u ON u.id = f.requester_id " +
                    "WHERE (f.user_id = ? OR f.friend_id = ?) " +
                    "  AND f.status = 'pending' " +
                    "  AND f.requester_id != ? " +
                    "ORDER BY u.login";

    // Поиск пользователей по логину (исключая текущего)
    private static final String FIND_NEW_FRIENDS_SQL =
            "SELECT u.id, u.login, u.first_name, u.last_name " +
                    "FROM users u " +
                    "WHERE LOWER(u.login) LIKE LOWER(?) " +
                    "  AND u.id != ? " +
                    "ORDER BY u.login " +
                    "LIMIT 20";

    // Создание заявки в друзья
    private static final String CREATE_FRIEND_SQL =
            "INSERT INTO friends (user_id, friend_id, requester_id, status) " +
                    "VALUES (?, ?, ?, 'pending') " +
                    "ON CONFLICT (user_id, friend_id) DO UPDATE " +
                    "SET status = 'pending', requester_id = EXCLUDED.requester_id";
    private static final String ACCEPT_FRIEND_SQL =
            "UPDATE friends SET status = 'accepted' " +
                    "WHERE user_id = ? AND friend_id = ?";

    private static final String DECLINE_FRIEND_SQL =
            "DELETE FROM friends " +
                    "WHERE user_id = ? AND friend_id = ?";

    private static final String ARE_USERS_FRIENDS_SQL =
            "SELECT COUNT(*) FROM friends " +
                    "WHERE user_id = ? AND friend_id = ? AND status = 'accepted'";

    public FriendsRepository(JdbcTemplate jdbcTemplate, RowMapper<FriendDto> mapper) {
        super(jdbcTemplate, mapper);
    }

    public List<FriendDto> getFriends(Long currentUserId) {
        return findMany(FIND_FRIENDS_SQL, currentUserId, currentUserId, currentUserId);
    }

    public void createFriend(Long fromUserId, Long toUserId) {
        Long first = fromUserId < toUserId ? fromUserId : toUserId;
        Long second = fromUserId < toUserId ? toUserId : fromUserId;
        update(CREATE_FRIEND_SQL, first, second, fromUserId);
    }

    public List<FriendDto> findRequestToFriends(Long currentUserId) {
        return findMany(FIND_REQUEST_TO_FRIENDS_SQL, currentUserId, currentUserId, currentUserId);
    }

    public List<FriendDto> findNewFriends(Long id, String userLogin) {
        String pattern = userLogin + "%";
        return findMany(FIND_NEW_FRIENDS_SQL, pattern, id);
    }

    public void acceptNewFriends(Long fromUserId, Long toUserId) {
        Long first = fromUserId < toUserId ? fromUserId : toUserId;
        Long second = fromUserId < toUserId ? toUserId : fromUserId;

        update(ACCEPT_FRIEND_SQL, first, second);
    }

    public void declineNewFriend(Long currentUserId, Long friendId) {
        Long first = currentUserId < friendId ? currentUserId : friendId;
        Long second = currentUserId < friendId ? friendId : currentUserId;

        delete(DECLINE_FRIEND_SQL, first, second);
    }

    public boolean areUsersFriends(Long currentUserId, Long friendId) {
        Long first = currentUserId < friendId ? currentUserId : friendId;
        Long second = currentUserId < friendId ? friendId : currentUserId;

        return exists(ARE_USERS_FRIENDS_SQL, first, second);
    }
}