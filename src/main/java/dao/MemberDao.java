package dao;

import domain.Member;
import errors.DataAccessException;
import java.util.List;

public interface MemberDao {
    void save(Member member) throws DataAccessException;
    void update(Member member) throws DataAccessException;
    void delete(Integer id) throws DataAccessException;
    Member findById(Integer id) throws DataAccessException;
    Member findByEmail(String email) throws DataAccessException;
    List<Member> findAll() throws DataAccessException;
    List<Member> findActiveMembers() throws DataAccessException;
    List<Member> findByName(String name) throws DataAccessException;
    boolean existsByEmail(String email) throws DataAccessException;
}