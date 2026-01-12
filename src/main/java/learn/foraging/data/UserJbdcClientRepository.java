package learn.foraging.data;

import learn.foraging.models.User;
import org.springframework.jdbc.core.simple.JdbcClient;

public class UserJbdcClientRepository implements UserRepository {

    private final JdbcClient jdbcClient;

    public UserJbdcClientRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public User findByEmail(String email) {
        final String sql = """
            select user_id, first_name, last_name, email, phone
            from `user`
            where email = ?;
            """;

        return jdbcClient.sql(sql)
                .param(email)
                .query(new UserMapper())
                .optional()
                .orElse(null);
    }

    @Override
    public User findById(int userId) {
        final String sql = """
            select user_id, first_name, last_name, email, phone
            from `user`
            where user_id = ?;
            """;

        return jdbcClient.sql(sql)
                .param(userId)
                .query(new UserMapper())
                .optional()
                .orElse(null);
    }
}
