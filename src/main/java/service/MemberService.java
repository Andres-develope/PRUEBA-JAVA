
package service;

import dao.MemberDao;
import dao.impl.MemberDaoImpl;
import domain.Member;
import errors.BadRequestException;
import errors.ConflictException;
import errors.NotFoundException;
import errors.ServiceException;

import java.util.List;

public class MemberService {
    private final MemberDao memberDao;
    
    public MemberService() {
        this.memberDao = new MemberDaoImpl();
    }
    

    public Member saveMember(Member member) throws ServiceException {
        try {
            validateMemberData(member);
            
            memberDao.save(member);
            return member;
            
        } catch (Exception e) {
            throw new ServiceException("Error saving member", e);
        }
    }
    

    public Member updateMember(Member member) throws ServiceException {
        try {
            if (member.getId() == null) {
                throw new BadRequestException("Member ID is required for update");
            }
            
            validateMemberData(member);
            
            memberDao.update(member);
            return member;
            
        } catch (Exception e) {
            throw new ServiceException("Error updating member", e);
        }
    }
    

    public void deleteMember(Integer memberId) throws ServiceException {
        try {
            if (memberId == null) {
                throw new BadRequestException("Member ID is required");
            }
            
            memberDao.delete(memberId);
            
        } catch (Exception e) {
            throw new ServiceException("Error deleting member", e);
        }
    }
    

    public Member findMemberById(Integer id) throws ServiceException {
        try {
            if (id == null) {
                throw new BadRequestException("Member ID is required");
            }
            
            Member member = memberDao.findById(id);
            if (member == null) {
                throw new NotFoundException("Member not found");
            }
            
            return member;
        } catch (Exception e) {
            throw new ServiceException("Error finding member by ID", e);
        }
    }
    

    public Member findMemberByEmail(String email) throws ServiceException {
        try {
            if (email == null || email.trim().isEmpty()) {
                throw new BadRequestException("Email is required");
            }
            
            Member member = memberDao.findByEmail(email.trim());
            if (member == null) {
                throw new NotFoundException("Member not found");
            }
            
            return member;
        } catch (Exception e) {
            throw new ServiceException("Error finding member by email", e);
        }
    }
    

    public List<Member> findAllMembers() throws ServiceException {
        try {
            return memberDao.findAll();
        } catch (Exception e) {
            throw new ServiceException("Error finding all members", e);
        }
    }
    

    public List<Member> findActiveMembers() throws ServiceException {
        try {
            return memberDao.findActiveMembers();
        } catch (Exception e) {
            throw new ServiceException("Error finding active members", e);
        }
    }
    

    public List<Member> findMembersByName(String name) throws ServiceException {
        try {
            if (name == null || name.trim().isEmpty()) {
                throw new BadRequestException("Name is required");
            }
            
            return memberDao.findByName(name.trim());
        } catch (Exception e) {
            throw new ServiceException("Error finding members by name", e);
        }
    }
    

    public boolean existsByEmail(String email) throws ServiceException {
        try {
            if (email == null || email.trim().isEmpty()) {
                throw new BadRequestException("Email is required");
            }
            
            return memberDao.existsByEmail(email.trim());
        } catch (Exception e) {
            throw new ServiceException("Error checking if email exists", e);
        }
    }
    

    private void validateMemberData(Member member) throws BadRequestException {
        if (member == null) {
            throw new BadRequestException("Member data is required");
        }
        
        if (member.getName() == null || member.getName().trim().isEmpty()) {
            throw new BadRequestException("Name is required");
        }
        
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            throw new BadRequestException("Email is required");
        }
        
        if (member.getStatus() == null) {
            throw new BadRequestException("Status is required");
        }
    }
}
