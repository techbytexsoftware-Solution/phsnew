package com.phs.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDto {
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
    private String sellerMobile;
    private String description;
    private String slug;
    private long categoryId;
    private long subCategoryId;
    private Set<String> imageUrls;
}