package com.example.demo.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import com.example.demo.entity.Order;


//senior dùng map, dự án nhỏ thì không cần phải dùng dao mổ trâu như vậy
public class OrderDTO { // order và order detail có mối quan hệ chặt chẽ, khác với role và user
    // có order thì mới có orderdetail và ngược lại. order là cha của order detail
    // nhưng bản thân nó
    // không thể đứng một mình
    public record ItemRequestDTO(
        @NotNull(message = "Product ID không được để trống")
        Long productId, 
        @Min(value = 1, message = "Số lượng tối thiểu là 1")
        Integer quantity) {
    }
    // public static ItemRequestDTO postItem(Long productId, Integer quantity) {
    // return new ItemRequestDTO(productId, quantity);
    // } đéo cần vì có sẵn hàm constructor cho ItemRequestDTO rồi

    //cần tạo ra orderRequestDTO để hứng list các item đổ vào
    public record OrderRequestDTO(
        @NotNull
        Long userId,
        @Valid
        List <OrderDTO.ItemRequestDTO> items
        // LocalDateTime createAt, user không có quyền gửi createAt về, không có quyền được set status
        // String status
        
    ) {} // không cần vì record có sẵn constructor truyền đầy đủ tham số vào rồi
 /*        public OrderRequestDTO create(UserDTO.Response user, List<ItemRequestDTO> itemRequestDTO
        ) {
            return new OrderRequestDTO(
                user.id(), 
                itemRequestDTO);
//                 2. Sự ngược đời về logic: "Input" vs "Output"
// Cái hàm create của mày đang nhận vào UserDTO.Response để đẻ ra OrderRequestDTO. Đây là một sự "quay xe" cực kỳ hiếm gặp trong thực tế:

// UserDTO.Response: Là dữ liệu đẩy ra cho khách xem (Output).

// OrderRequestDTO: Là dữ liệu khách gửi lên để đặt hàng (Input).

// Trong một luồng xử lý chuẩn, đéo ai lại lấy cái "kết quả trả về" của thằng User để đi tạo một cái "yêu cầu" của thằng Order ngay trong chính cái Class DTO đó cả. Nếu mày muốn tạo Order từ một User có sẵn, mày làm việc đó ở tầng Service bằng cách dùng Entity, chứ đéo ai đi vòng qua DTO kiểu đó.
        }
    }
*/
// 1. Trường hợp 1: Client gửi "trọc" (Truyền userId trong JSON)
// Đây là cách mày đang làm. Thằng Frontend nó gửi lên: { "userId": 1, "items": [...] }.

// Tại Controller: Mày đéo cần "lấy" cái gì cả. Thằng Spring + Jackson nó tự nhặt cái số 1 trong JSON, nó ném vào cái Long userId trong OrderRequestDTO cho mày.

// Cái hàm create của mày: Lúc này nó hoàn toàn phế vật. Vì Spring nó dùng Constructor mặc định của record để tạo Object rồi, nó đéo thèm nhìn cái hàm create mày viết đâu.

// 2. Trường hợp 2: Lấy từ "Token" (Dân Pro dùng cái này)
// Trong các dự án thực tế, đéo ai bắt khách gửi userId lên cả (vì thằng khách có thể sửa ID thành của người khác để phá hoại).

// Người ta lấy ID từ Security Context (sau khi mày đăng nhập và có JWT).

// Tại Controller: Mày chỉ nhận List<ItemRequestDTO> items. Còn userId mày lấy từ Authentication object của Spring Security.

// Lúc này: Mày truyền cái Long userId đó xuống Service cùng với cái List items.

    //phần response đã validate ở bước entity và lưu vào DB rồi, chỉ đẩy lên fe thôi, không cần validate lại nữa
    public record SummaryResponse(Long id, Long userId, BigDecimal totalPrice,
            String status, LocalDateTime createdAt) {
        public static SummaryResponse from(Order order) {
            return new SummaryResponse(order.getId(), order.getUserId(), order.getTotalPrice(), order.getStatus(),
                    order.getCreatedAt());
        }
    }


    public record DetailResponse(Long id, Long userId, BigDecimal totalPrice,
            String status, LocalDateTime createdAt, List<OrderDetailDTO.Response> items) {
        public static DetailResponse from(Order order) {
            return new DetailResponse(
                    order.getId(),
                    order.getUserId(),
                    order.getTotalPrice(),
                    order.getStatus(),
                    order.getCreatedAt(),
                    order.getOrderDetails().stream()
                            .map((o) -> OrderDetailDTO.Response.from(o))
                            .toList());

            // 2. Cách truyền thống (Mọi phiên bản Java 8+)
            // Dùng Collectors.toList(). Cách này trả về một ArrayList thông thường (có thể
            // sửa đổi được).
            //Lưu ý rằng OrderDetail khác với OrderDetail.Response, đây là hai class khác nhau
        }
    }

}


// 2. Record có Getter và Setter không?
// Đây là chỗ khác biệt lớn nhất với Class + Lombok:

// Getter (CÓ, nhưng khác kiểu): Nó tự sinh ra các hàm để lấy dữ liệu, nhưng đéo có tiền tố get.

// Ví dụ: Nếu mày có trường productId, thì hàm lấy dữ liệu sẽ là productId(), chứ đéo phải là getProductId().

// Setter (ĐÉO CÓ): record được sinh ra để làm dữ liệu bất biến (Immutable).

// Tất cả các field trong record đều là private final.

// Một khi mày đã new nó ra và truyền giá trị vào Constructor, mày đéo bao giờ thay đổi được giá trị bên trong nó nữa.

// Vì đéo thay đổi được, nên sinh ra hàm set để làm cái gì?