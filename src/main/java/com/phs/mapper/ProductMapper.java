package com.phs.mapper;

import com.phs.dto.ProductDto;
import com.phs.model.Product;

public class ProductMapper {

    public static ProductDto mapToProductDto(Product product) {
        ProductDto dto = new ProductDto();
        dto.setId(product.getId());
        dto.setName(product.getName());
        dto.setCode(product.getCode());
        dto.setPackingNo(product.getPackingNo());
        dto.setGstNo(product.getGstNo());
        dto.setHsnCode(product.getHsnCode());
        dto.setManufactureDate(product.getManufactureDate());
        dto.setManufactureTime(product.getManufactureTime());
        dto.setContent(product.getContent());
        dto.setBatchCode(product.getBatchCode());
        dto.setExpiryDate(product.getExpiryDate());
        dto.setBatchNo(product.getBatchNo());
        dto.setBasePrice(product.getBasePrice());
        dto.setDiscountedPrice(product.getDiscountedPrice());
        dto.setStockQuantity(product.getStockQuantity());
        dto.setDiscountPercentage(product.getDiscountPercentage());
        dto.setDescription(product.getDescription());
        dto.setSellerMobile(product.getSeller().getMobile());
        dto.setSlug(product.getSlug());
        dto.setCategoryId(product.getProductCategory().getId());
        dto.setSubCategoryId(product.getProductSubCategory().getId());
        dto.setImageUrls(product.getImageUrls());
        return dto;
    }
}