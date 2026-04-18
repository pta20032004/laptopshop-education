package com.example.demo.dto;

import com.example.demo.entity.User;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//senior dùng map, dự án nhỏ thì không cần phải dùng dao mổ trâu như vậy
public class UserDTO {
    public static final String DEFAULT_AVATAR = "default.png"; // Ngăn 1: Chỉ chứa những gì cần để tạo mới

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Create { // dùng class thay vì record với thymeleaf,
        @NotBlank
        String fullName;

        @NotBlank
        String password;

        @NotBlank
        String email;

        // Tạm để User tự chọn Role
        public User toEntity() {
            return User.builder().fullName(fullName)
                    .password(password) // cần encoder ở service
                    .email(email)
                    .avatar(DEFAULT_AVATAR)
                    .role(null)
                    .build();
        }
    } // thằng này chỉ nhận dữ liệu từ fe

    // Ngăn 2: Chỉ chứa những gì được phép sửa
    public record Update(
            String fullName,
            String address) {
        // public User toEntity() {
        // User user = User.builder().fullName(fullName).avatar(avatar).build();
        // return user;
        // } không ổn vì trả về một đối tượng user mới chứ có thay đổi được user cần
        // update đâu
        public void updateEntity(User user) {
            if (fullName != null && !fullName.isBlank())
                user.setFullName(fullName);
            if (address != null && !address.isBlank()) // empty chấp nhận " "
                user.setAddress(address);
        }
    }

    // Ngăn 3: Chỉ chứa những gì an toàn để hiện ra màn hình
    public record Response(
            // @NotNull thừa thãi, chỉ cần valid dữ liệu đầu vào thôi
            // Spring có thể làm được nhưng không nên làm như vậy, vì nếu có lỗi thì sever
            // sẽ trả về lỗi 500, người dùng không thể làm gì được
            Long id,

            String fullName,

            // @NotBlank
            String email,
            String avatar, 
            String address
            // RoleDTO.Response role
            ) {
        public static Response from(User user) {
            return new Response(user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getAvatar(),
                user.getAddress());
        }
    }
}