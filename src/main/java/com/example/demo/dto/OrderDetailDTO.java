package com.example.demo.dto;

import java.math.BigDecimal;
import com.example.demo.entity.OrderDetail;

//senior dùng map, dự án nhỏ thì không cần phải dùng dao mổ trâu như vậy
public class OrderDetailDTO {
    // Order nhận request Item rồi tạo thành các
    // order detail
    // chúng ta tạo ra một record để đọc các giá trị trước khi ghi vào
    // public record Create(Long quantity, BigDecimal price, )
    // à, tức là tao cần productId và quantity.
    // Trong lúc đó, tao đã xác định được product_id và quantity thông qua
    // ItemRequestDTO rồi, tiếp theo là price, chúng xuống DB để lấy. Order_id là
    // phần của thằng OrderDTO và DB đảm nhận rồi. NHư vậy tất cả trường chúng ta
    // cần đều đã được xác nhận. CHúng ta không cần thiết xác minh chúng thêm một
    // lần nữa. Với OrderDetailDTO, ta chỉ cần tạo response là được
    public record Response(Long id, Long quantity, BigDecimal price, Long productId, String productName) {
        public static Response from(OrderDetail orderDetail) {
            return new Response(orderDetail.getId(), orderDetail.getQuantity(), orderDetail.getPrice(),
                    orderDetail.getProduct().getId(), orderDetail.getProduct().getName());
        }
    }
}
