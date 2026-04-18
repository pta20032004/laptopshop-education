package com.example.demo.entity;

import java.math.BigDecimal;
import java.util.List;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "products")
// @Data // Tự động tạo Getter, Setter, toString, EqualsAndHashCode
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder  // để cho MockTest
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    //String mapping thành VARCHAR(255) trong relational database
    @Column( columnDefinition = "TEXT") //tối đa lên tới 1 GB
    private String name;

    private BigDecimal price;

    private String image;

    @Column(name = "detail_desc", columnDefinition = "TEXT")
    private String detailDesc;

    @Column(name = "short_desc", length = 500)
    private String shortDesc;

    private Long quantity;

    private Long sold;

    private String factory;

    private String target; // Đối tượng khách hàng

    @OneToMany(mappedBy = "product")
    private List<OrderDetail> orderDetails;
}