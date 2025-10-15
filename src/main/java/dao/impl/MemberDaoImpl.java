package dao.impl;

import config.DatabaseConfig;
import dao.MemberDao;
import domain.Member;
import errors.DataAccessException;
import util.Logger;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDaoImpl implements MemberDao {
    @Override
    public void save(Member member) throws DataAccessException {
        String sql = "INSERT INTO members (name, email, status, created_at) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getStatus().name());
            stmt.setTimestamp(4, member.getCreatedAt());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Creating member failed, no rows affected");
            }
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    member.setId(generatedKeys.getInt(1));
                } else {
                    throw new DataAccessException("Creating member failed, no ID obtained");
                }
            }
            conn.commit();
            Logger.logInfo("Member saved successfully: " + member.getName());
        } catch (SQLException e) {
            Logger.logError("Error saving member: " + member.getName(), e);
            throw new DataAccessException("Error saving member", e);
        }
    }

    @Override
    public void update(Member member) throws DataAccessException {
        String sql = "UPDATE members SET name = ?, email = ?, status = ?, created_at = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, member.getName());
            stmt.setString(2, member.getEmail());
            stmt.setString(3, member.getStatus().name());
            stmt.setTimestamp(4, member.getCreatedAt());
            stmt.setInt(5, member.getId());
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Member not found for update: " + member.getId());
            }
            conn.commit();
            Logger.logInfo("Member updated successfully: " + member.getName());
        } catch (SQLException e) {
            Logger.logError("Error updating member: " + member.getId(), e);
            throw new DataAccessException("Error updating member", e);
        }
    }

    @Override
    public void delete(Integer id) throws DataAccessException {
        String sql = "DELETE FROM members WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataAccessException("Member not found for deletion: " + id);
            }
            conn.commit();
            Logger.logInfo("Member deleted successfully: " + id);
        } catch (SQLException e) {
            Logger.logError("Error deleting member: " + id, e);
            throw new DataAccessException("Error deleting member", e);
        }
    }

    @Override
    public Member findById(Integer id) throws DataAccessException {
        String sql = "SELECT * FROM members WHERE id = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            Logger.logError("Error finding member by ID: " + id, e);
            throw new DataAccessException("Error finding member by ID", e);
        }
    }

    @Override
    public Member findByEmail(String email) throws DataAccessException {
        String sql = "SELECT * FROM members WHERE email = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMember(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            Logger.logError("Error finding member by email: " + email, e);
            throw new DataAccessException("Error finding member by email", e);
        }
    }

    @Override
    public List<Member> findAll() throws DataAccessException {
        String sql = "SELECT * FROM members ORDER BY name";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding all members", e);
            throw new DataAccessException("Error finding all members", e);
        }
        return members;
    }

    @Override
    public List<Member> findActiveMembers() throws DataAccessException {
        String sql = "SELECT * FROM members WHERE status = 'ACTIVE' ORDER BY name";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }
        } catch (SQLException e) {
            Logger.logError("Error finding active members", e);
            throw new DataAccessException("Error finding active members", e);
        }
        return members;
    }

    @Override
    public List<Member> findByName(String name) throws DataAccessException {
        String sql = "SELECT * FROM members WHERE LOWER(name) LIKE LOWER(?) ORDER BY name";
        List<Member> members = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + name + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    members.add(mapResultSetToMember(rs));
                }
            }
        } catch (SQLException e) {
            Logger.logError("Error finding members by name: " + name, e);
            throw new DataAccessException("Error finding members by name", e);
        }
        return members;
    }

    @Override
    public boolean existsByEmail(String email) throws DataAccessException {
        String sql = "SELECT COUNT(*) FROM members WHERE email = ?";
        try (Connection conn = DatabaseConfig.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
        } catch (SQLException e) {
            Logger.logError("Error checking if email exists: " + email, e);
            throw new DataAccessException("Error checking if email exists", e);
        }
    }

    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        Member member = new Member();
        member.setId(rs.getInt("id"));
        member.setName(rs.getString("name"));
        member.setEmail(rs.getString("email"));
        member.setStatus(Member.Status.valueOf(rs.getString("status")));
        member.setCreatedAt(rs.getTimestamp("created_at"));
        return member;
    }
}