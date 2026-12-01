package repository;

import java.util.List;

import model.User;

public interface UserRepository {

    List<User> loadUsers();

    void saveUsers(List<User> users);
}