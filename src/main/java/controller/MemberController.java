
package controller;

import domain.Member;
import service.MemberService;

import java.util.HashMap;

public class MemberController {
    private final MemberService memberService;

    public MemberController() {
        this.memberService = new MemberService();
    }

    public HashMap<String, String> createMember(String name, String email, String status) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (name == null || name.trim().isEmpty()) {
                response.put("status", "400");
                response.put("message", "El nombre es obligatorio");
                return response;
            }
            if (email == null || email.trim().isEmpty()) {
                response.put("status", "400");
                response.put("message", "El email es obligatorio");
                return response;
            }
            Member member = new Member();
            member.setName(name);
            member.setEmail(email);
            member.setStatus("ACTIVE".equalsIgnoreCase(status) ? Member.Status.ACTIVE : Member.Status.INACTIVE);
            member.setCreatedAt(new java.sql.Timestamp(System.currentTimeMillis()));
            memberService.saveMember(member);
            response.put("status", "201");
            response.put("message", "Socio registrado exitosamente");
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al registrar el socio: " + e.getMessage());
            return response;
        }
    }

    public HashMap<String, String> updateMember(Integer id, String name, String email, String status) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (id == null || id <= 0) {
                response.put("status", "400");
                response.put("message", "El ID es obligatorio");
                return response;
            }
            Member member = memberService.findMemberById(id);
            if (name != null && !name.trim().isEmpty()) {
                member.setName(name);
            }
            if (email != null && !email.trim().isEmpty()) {
                member.setEmail(email);
            }
            if (status != null) {
                member.setStatus("ACTIVE".equalsIgnoreCase(status) ? Member.Status.ACTIVE : Member.Status.INACTIVE);
            }
            memberService.updateMember(member);
            response.put("status", "200");
            response.put("message", "Socio actualizado exitosamente");
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al actualizar el socio: " + e.getMessage());
            return response;
        }
    }

    public HashMap<String, String> deleteMember(int id) {
        HashMap<String, String> response = new HashMap<>();
        try {
            if (id <= 0) {
                response.put("status", "400");
                response.put("message", "ID inválido");
                return response;
            }
            memberService.deleteMember(id);
            response.put("status", "200");
            response.put("message", "Socio eliminado exitosamente");
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al eliminar el socio: " + e.getMessage());
            return response;
        }
    }

    public HashMap<String, String> getAllMembers() {
        HashMap<String, String> response = new HashMap<>();
        try {
            java.util.List<Member> members = memberService.findAllMembers();
            if (members.isEmpty()) {
                response.put("status", "404");
                response.put("message", "No hay socios registrados");
            } else {
                StringBuilder sb = new StringBuilder();
                for (Member m : members) {
                    sb.append("ID: ").append(m.getId())
                      .append(", Nombre: ").append(m.getName())
                      .append(", Email: ").append(m.getEmail())
                      .append(", Estado: ").append(m.getStatus())
                      .append("\n");
                }
                response.put("status", "200");
                response.put("message", sb.toString());
            }
            return response;
        } catch (Exception e) {
            response.put("status", "500");
            response.put("message", "Error al obtener los socios: " + e.getMessage());
            return response;
        }
    }
}