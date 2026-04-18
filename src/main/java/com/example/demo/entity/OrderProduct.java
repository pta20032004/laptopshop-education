package com.example.demo.entity;
// KHÔNG DÙNG NỮA, ĐÂY LÀ KIỂU TRUYỀN THỐNG, dùng khi không cần lưu gì ở bảng trung gian
public class OrderProduct {

}
// import jakarta.persistence.Column;
// import jakarta.persistence.Entity;
// import jakarta.persistence.Id;
// import jakarta.persistence.IdClass;
// import jakarta.persistence.JoinColumn;
// import jakarta.persistence.ManyToOne;
// import jakarta.persistence.Table;
// import lombok.AllArgsConstructor;
// import lombok.Data;
// import lombok.Getter;
// import lombok.NoArgsConstructor;
// import lombok.Setter;

// // 1. Tạo class phụ (để trong cùng package hoặc package riêng)
// // Trong Java, Serializable là một Interface cực kỳ đặc biệt. Nó không có bất kỳ phương thức nào bên trong (gọi là Marker Interface - Giao diện đánh dấu).

// // Khi bạn cho một Class implements Serializable, bạn đang dán một cái "tem kiểm định" lên Class đó để báo với Java rằng: "Đối tượng của Class này có thể
// //  biến thành một chuỗi Byte để đem đi cất giữ hoặc gửi đi xa."
// @Data // Lombok sẽ tự tạo equals và hashCode
// class OrderProductId implements java.io.Serializable {
//     private Long orderId;
//     private Long productId;
// }

// @Entity
// @Table(name = "order_product")
// // gom nhóm bộ đôi thành 1 chỉnh thể
// @IdClass(OrderProductId.class) // <--- Khai báo dùng class phụ
// @AllArgsConstructor
// @NoArgsConstructor
// @Getter
// @Setter
// public class OrderProduct {

//     @Id // Đánh dấu đây là 1 phần của khóa chính
//     @Column(name = "order_id")
//     private Long orderId;

//     @Id // Đánh dấu đây là phần còn lại của khóa chính
//     @Column(name = "product_id")
//     private Long productId;

//     private Long quantity; // bản chất là class

//     @ManyToOne
//     @JoinColumn(name = "order_id", insertable = false, updatable = false)
//     // Thêm insertable = false, updatable = false vào bên @ManyToOne. Nghĩa là: "Mọi
//     // việc thêm mới hay sửa cột order_id hãy dùng biến orderId, còn biến order này
//     // tao chỉ dùng để Read (Join) thôi".
//     private Order order;
//     //Một cột vật lý chỉ được phép do một biến duy nhất quản lý việc ghi (write).

//     @ManyToOne
//     @JoinColumn(name = "product_id", insertable = false, updatable = false)
//     private Product product;
// }
