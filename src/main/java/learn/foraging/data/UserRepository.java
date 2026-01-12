package learn.foraging.data;

import learn.foraging.models.User;

public interface UserRepository {
    User findByEmail(String email);
    User findById(int userId);
}