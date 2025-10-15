package service;

import java.util.List;
import dao.UserDao;
import dao.impl.UserDaoImpl;
import domain.SessionContext;
import domain.User;
import errors.ServiceException;
import errors.UnauthorizedException;

public class AuthService {
    private final UserDao userDao;
    private final SessionContext sessionContext;
    
    public AuthService() {
        this.userDao = new UserDaoImpl();
        this.sessionContext = SessionContext.getInstance();
    }
    

    public User authenticate(String username, String password) throws ServiceException {
        try {
            if (username == null || username.trim().isEmpty()) {
                throw new ServiceException("Username is required");
            }
            
            if (password == null || password.trim().isEmpty()) {
                throw new ServiceException("Password is required");
            }
            
            User user = userDao.findByUsername(username.trim());
            
            if (user == null) {
                throw new ServiceException("Invalid username or password");
            }
            
            if (!user.isActive()) {
                throw new ServiceException("User account is inactive");
            }
            
            if (!password.equals(user.getPassword())) {
                throw new ServiceException("Invalid username or password");
            }
            
            sessionContext.setCurrentUser(user);
            return user;
            
        } catch (Exception e) {
            if (e instanceof ServiceException) {
                throw e;
            }
            throw new ServiceException("Authentication error", e);
        }
    }
    

    public void logout() {
        sessionContext.logout();
    }
    

    public User getCurrentUser() {
        return sessionContext.getCurrentUser();
    }
    

    public boolean isAuthenticated() {
        return sessionContext.isLoggedIn();
    }
    

    public boolean hasAdminPrivileges() {
    return sessionContext.isAdmin();
    }
    

    public void validateAdminAccess() throws UnauthorizedException {
        if (!isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }
        
        if (!hasAdminPrivileges()) {
            throw new UnauthorizedException("Admin privileges required");
        }
    }
    

    // Métodos del DAO
    public void saveUser(User user) throws ServiceException {
        try {
            userDao.save(user);
        } catch (Exception e) {
            throw new ServiceException("Error saving user", e);
        }
    }

    public void updateUser(User user) throws ServiceException {
        try {
            userDao.update(user);
        } catch (Exception e) {
            throw new ServiceException("Error updating user", e);
        }
    }

    public void deleteUser(Integer id) throws ServiceException {
        try {
            userDao.delete(id);
        } catch (Exception e) {
            throw new ServiceException("Error deleting user", e);
        }
    }

    public User findUserById(Integer id) throws ServiceException {
        try {
            return userDao.findById(id);
        } catch (Exception e) {
            throw new ServiceException("Error finding user by ID", e);
        }
    }

    public List<User> findAllUsers() throws ServiceException {
        try {
            return userDao.findAll();
        } catch (Exception e) {
            throw new ServiceException("Error finding all users", e);
        }
    }

    public List<User> findUsersByRole(User.Role role) throws ServiceException {
        try {
            return userDao.findByRole(role);
        } catch (Exception e) {
            throw new ServiceException("Error finding users by role", e);
        }
    }

    public boolean existsByUsername(String username) throws ServiceException {
        try {
            return userDao.existsByUsername(username);
        } catch (Exception e) {
            throw new ServiceException("Error checking if username exists", e);
        }
    }
}
