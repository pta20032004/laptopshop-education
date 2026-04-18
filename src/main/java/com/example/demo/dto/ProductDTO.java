package com.example.demo.dto;

import java.math.BigDecimal;

import com.example.demo.entity.Product;

//senior dùng map, dự án nhỏ thì không cần phải dùng dao mổ trâu như vậy
public class ProductDTO { //response là một static class vì nó nhả về 1 record nhưng ProductDTO thì là một instance class
    private final static String DEFAULT_PRODUCT_IMAGE = "default.png";

    public record Create(String name, BigDecimal price, String image,
            Long quantity, String factory, String target,
            String shortDesc, String detailDesc) {
        public Product toEntity() {
            return Product.builder()
                    .name(name)
                    .price(price)
                    .image(image != null ? image : DEFAULT_PRODUCT_IMAGE)
                    .quantity(quantity)
                    .factory(factory)
                    .target(target)
                    .shortDesc(shortDesc)
                    .detailDesc(detailDesc)
                    .build();
        }
    }

    public record Update(String image, Long quantity, String shortDesc, String detailDesc,
            String factory, String target) {
        public void updateEntity(Product product) {
            if (image != null)
                product.setImage(image);
            if (quantity != null)
                product.setQuantity(quantity);
            if (shortDesc != null)
                product.setShortDesc(shortDesc);
            if (detailDesc != null)
                product.setDetailDesc(detailDesc);
            if (factory != null)
                product.setFactory(factory);
            if (target != null)
                product.setTarget(target);
        }
    }
    public record Response(Long id, String name, String image, String shortDesc, Long quantity,
        String factory, String target) {
            //đang cần tạo đối tượng Respone, không thêm static vào rồi lại khởi tạo respone??
            public static Response from(Product p) { 
                return new Response(p.getId(), p.getName(), p.getImage(), p.getShortDesc(), p.getQuantity(),
                p.getFactory(), p.getTarget());
            }
        }
}
