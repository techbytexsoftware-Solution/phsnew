package com.phs.service;

import com.phs.dto.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {

    ProductResponse getAllProducts(int pageNo, int pageSize, String sortBy, String sortDirection);

    ProductDto addProduct(String productDto, MultipartFile[] images) throws IOException;

    void deleteProduct(Long productId);

    List<ProductWithCategoryDto> getProductsByLocation(Double toLatitude, Double toLongitude);

    ProductCategoryDto addProductCategory(String productCategory);

    ProductDto getProductBySlug(String slug);

    ProductSubCategoryDto addProductSubCategory(String productSubCategory);
}
