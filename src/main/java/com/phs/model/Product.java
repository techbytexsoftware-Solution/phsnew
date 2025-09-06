package com.phs.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int code;
    private String packingNo;
    private String gstNo;
    private String hsnCode;
    private LocalDate manufactureDate;
    private LocalTime manufactureTime;
    private String content;
    private String batchCode;
    private LocalDate expiryDate;
    private String batchNo;
    private BigDecimal basePrice;
    private BigDecimal discountedPrice;
    private int stockQuantity;
    private float discountPercentage;
    private String description;
    private String slug;

    @ManyToOne
    @JoinColumn(name = "seller_mobile")
    private User seller;

    @ManyToOne
    private ProductCategory productCategory;

    @ManyToOne
    private ProductSubCategory productSubCategory;

    @ElementCollection
    @Column(name = "image_url")
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @org.hibernate.annotations.Cascade(org.hibernate.annotations.CascadeType.DELETE_ORPHAN)
    private Set<String> imageUrls;
}
