package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
// Khi bạn gắn Annotation này lên một Class, Lombok sẽ tự động sinh ra một Constructor chứa 
// tất cả các tham số tương ứng với các trường (fields) mà bạn đã khai báo trong Class đó.
// Khi dùng AllArgs, thì bắt buộc phải thêm vào NoArg, lúc đầu khi không có constructor nào,
// java nó đã mặc định tạo một constructor không tham số cho class đó
//Tạo Object nhanh trong Unit Test hoặc Service
//Hỗ trợ Constructor Injection (Quan trọng!)
// Trong Spring Boot, cách tốt nhất để Dependency Injection (tiêm bean) không phải là dùng @Autowired lên field,
//  mà là dùng Constructor.
@Getter
@Setter
@Builder //Mock Test
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false, length = 100)
    private String email;
    @NotBlank(message = "Khong duoc de trong")
    private String password;
    private String fullName;
    private String address;
    private String phone;
    private String avatar;

    @ManyToOne(fetch = FetchType.LAZY) //khi nào cần mới load dữ liệu lên
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private Role role;

    // Nếu muốn toString, hãy loại bỏ trường role để tránh lỗi đệ quy/lazy load
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                '}';
    }

}
