package com.phs.controller;

import com.phs.dto.*;
import com.phs.service.ProductService;
import com.phs.util.AppConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    //http://localhost:8080/api/v1/product/showAllProduct
    @GetMapping("/showAllProduct")
    public ResponseEntity<ProductResponse> getAllProducts(
            @RequestParam(value = "pageNo", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER, required = false) int pageNo,
            @RequestParam(value = "pageSize", defaultValue = AppConstants.DEFAULT_PAGE_SIZE, required = false) int pageSize,
            @RequestParam(value = "sortBy", defaultValue = AppConstants.DEFAULT_SORT_BY, required = false) String sortBy,
            @RequestParam(value = "sortDirection", defaultValue = AppConstants.DEFAULT_SORT_DIRECTION, required = false) String sortDirection) {
        ProductResponse productResponse = productService.getAllProducts(pageNo, pageSize, sortBy, sortDirection);
        if (productResponse.getContent().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(productResponse);
    }

    //http://localhost:8080/api/v1/product/add
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProductDto> addProduct(@RequestPart("product") String productJson, @RequestPart("images") MultipartFile[] images) throws IOException {
        ProductDto createdProduct = productService.addProduct(productJson, images);
        return new ResponseEntity<>(createdProduct, HttpStatus.CREATED);
    }

    //http://localhost:8080/api/v1/product/delete/{id}
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    //http://localhost:8080/api/v1/product/location/latitude/longitude
    @GetMapping("/location/{latitude}/{longitude}")
    public ResponseEntity<List<ProductWithCategoryDto>> getProductByLocation(@PathVariable Double latitude, @PathVariable Double longitude) {
        List<ProductWithCategoryDto> productDtos = productService.getProductsByLocation(latitude, longitude);
        if (productDtos.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(productDtos);
    }

    //http://localhost:8080/api/v1/product/category/add
    @PostMapping("/category/add")
    public ResponseEntity<ProductCategoryDto> addCategory(@RequestParam String productCategory) {
        if (productCategory == null || productCategory.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        ProductCategoryDto productCategoryDto = productService.addProductCategory(productCategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(productCategoryDto);
    }

    //http://localhost:8080/api/v1/product/sub-category/add
    @PostMapping("/sub-category/add")
    public ResponseEntity<ProductSubCategoryDto> addSubCategory(@RequestParam String productSubCategory) {
        if (productSubCategory == null || productSubCategory.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        ProductSubCategoryDto productCategoryDto = productService.addProductSubCategory(productSubCategory);
        return ResponseEntity.status(HttpStatus.CREATED).body(productCategoryDto);
    }

    //http://localhost:8080/api/v1/product/slug/{slug}
    @GetMapping("/slug/{slug}")
    public ResponseEntity<ProductDto> getProductBySlug(@PathVariable String slug) {
        if (slug == null || slug.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        ProductDto productDto = productService.getProductBySlug(slug);
        return ResponseEntity.ok(productDto);
    }
}
