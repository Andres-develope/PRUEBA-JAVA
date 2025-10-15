package dao;

import domain.User;
import errors.DataAccessException;
import java.util.List;

public interface UserDao {
    void save(User user) throws DataAccessException;
    void update(User user) throws DataAccessException;
    void delete(Integer id) throws DataAccessException;
    User findById(Integer id) throws DataAccessException;
    User findByUsername(String username) throws DataAccessException;
    List<User> findAll() throws DataAccessException;
    List<User> findByRole(User.Role role) throws DataAccessException;
    boolean existsByUsername(String username) throws DataAccessException;
}