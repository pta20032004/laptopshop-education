package com.example.demo.dto;

import com.example.demo.entity.Role;

//senior dùng map, dự án nhỏ thì không cần phải dùng dao mổ trâu như vậy
public class RoleDTO {
    public record Response(String roleName, String description) {
        public static Response from(Role role) {
            return new Response(role.getName(), role.getDescription());
        }
    }
}
