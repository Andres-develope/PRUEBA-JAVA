package dao.impl;

import config.DatabaseConfig;
import dao.UserDao;
import domain.User;
import errors.DataAccessException;
import util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDaoImpl implements UserDao {
    
    @Override
    public void save(User user) throws DataAccessException {
        // Decorador: valores por defecto
    if (user.getRole() == null) user.setRole(User.Role.ASSISTANT);
    if (user.getStatus() == null) user.setStatus(User.Status.ACTIVE);
    if (user.getCreatedAt() == null) user.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));

    String sql = "INSERT INTO users (username, password, role, status, created_at) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setString(4, user.getStatus().name());
            stmt.setTimestamp(5, user.getCreatedAt());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Creating user failed, no rows affected");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                } else {
                    throw new DataAccessException("Creating user failed, no ID obtained");
                }
            }
            conn.commit();
            Logger.logInfo("[POST] /users - User saved successfully: " + user.getUsername());
        } catch (SQLException e) {
            Logger.logError("[POST] /users - Error saving user: " + user.getUsername(), e);
            throw new DataAccessException("Error saving user", e);
        }
    }
    
    @Override
    public void update(User user) throws DataAccessException {
    String sql = "UPDATE users SET username = ?, password = ?, role = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole().name());
            stmt.setString(4, user.getStatus().name());
            stmt.setInt(5, user.getId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("User not found for update: " + user.getId());
            }
            conn.commit();
            Logger.logInfo("[PATCH] /users/" + user.getId() + " - User updated successfully: " + user.getUsername());
        } catch (SQLException e) {
            Logger.logError("[PATCH] /users/" + user.getId() + " - Error updating user", e);
            throw new DataAccessException("Error updating user", e);
        }
    }
    
    @Override
    public void delete(Integer id) throws DataAccessException {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("User not found for deletion: " + id);
            }
            conn.commit();
            Logger.logInfo("[DELETE] /users/" + id + " - User deleted successfully");
        } catch (SQLException e) {
            Logger.logError("[DELETE] /users/" + id + " - Error deleting user", e);
            throw new DataAccessException("Error deleting user", e);
        }
    }
    
    @Override
    public User findById(Integer id) throws DataAccessException {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            Logger.logError("Error finding user by ID: " + id, e);
            throw new DataAccessException("Error finding user by ID", e);
        }
    }
    
    @Override
    public User findByUsername(String username) throws DataAccessException {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            Logger.logError("Error finding user by username: " + username, e);
            throw new DataAccessException("Error finding user by username", e);
        }
    }
    
    
    @Override
    public List<User> findAll() throws DataAccessException {
        String sql = "SELECT * FROM users ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
        } catch (SQLException e) {
            Logger.logError("Error finding all users", e);
            throw new DataAccessException("Error finding all users", e);
        }
        
        return users;
    }
    
    
    @Override
    public boolean existsByUsername(String username) throws DataAccessException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
            
        } catch (SQLException e) {
            Logger.logError("Error checking if username exists: " + username, e);
            throw new DataAccessException("Error checking if username exists", e);
        }
    }

    @Override
    public List<User> findByRole(User.Role role) throws DataAccessException {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY username";
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, role.name());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding users by role: " + role, e);
            throw new DataAccessException("Error finding users by role", e);
        }
        return users;
    }

    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password"),
            User.Role.valueOf(rs.getString("role")),
            User.Status.valueOf(rs.getString("status")),
            rs.getTimestamp("created_at")
        );
    }
}

