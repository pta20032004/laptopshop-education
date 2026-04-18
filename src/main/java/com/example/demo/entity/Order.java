package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "orders")
@Getter
@Setter
@Builder // để cho mockTest
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private BigDecimal totalPrice;
    // cần thêm một enum cho khai báo trạng thái
    @Builder.Default
    private String status = "PENDING"; // tạm thời dùng String status để lưu trạng thái

    @CreationTimestamp // Tự động lưu ngày tạo
    private LocalDateTime createdAt;

    @Builder.Default // Quan trọng: Để Builder không làm list bị null
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public void addOrderDetail(OrderDetail detail) {
        this.orderDetails.add(detail);
        detail.setOrder(this);
    }
}

//Việc load 100 orderDetail lên RAM tốn rất ít thôi
//Trong các dự án lớn, điều người ta sợ là việc nghẽn IO nhiều hơn
//cascade = CascadeType.ALL Khi thằng cha được save xuống DB, thằng con sẽ được save xuống DB theo
//CascadeType.REMOVE + orphanRemoval = true mặc dù CascadeType.ALL đã bao gồm việc remove nhưng đó là remove khỏi List chứ không phải remove khỏi database
//Nếu không có hàm addOrderDetail thì nó chỉ save xuống OrderDetail với ID = null
