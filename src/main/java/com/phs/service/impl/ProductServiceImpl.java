package com.phs.service.impl;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.DeleteObjectRequest;
import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.phs.dto.*;
import com.phs.exception.ResourceNotFoundException;
import com.phs.mapper.ProductMapper;
import com.phs.model.Product;
import com.phs.model.ProductCategory;
import com.phs.model.ProductSubCategory;
import com.phs.model.User;
import com.phs.repository.ProductCategoryRepository;
import com.phs.repository.ProductRepository;
import com.phs.repository.ProductSubCategoryRepository;
import com.phs.repository.UserRepository;
import com.phs.service.ProductService;
import com.phs.util.GeoUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {

    @Value("${bucketName}")
    private String bucketName;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final ProductCategoryRepository productCategoryRepository;
    private final ProductSubCategoryRepository productSubCategoryRepository;
    private final AmazonS3 s3Client;
    private static final Logger LOGGER = LoggerFactory.getLogger(ProductServiceImpl.class);

    public ProductServiceImpl(ProductCategoryRepository productCategoryRepository, ProductRepository productRepository, UserRepository userRepository, ProductSubCategoryRepository productSubCategoryRepository, AmazonS3 s3Client) {
        this.productCategoryRepository = productCategoryRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.productSubCategoryRepository = productSubCategoryRepository;
        this.s3Client = s3Client;
    }

    @Override
    public ProductResponse getAllProducts(int pageNo, int pageSize, String sortBy, String sortDirection) {
        Sort sort = sortDirection.equalsIgnoreCase(Sort.Direction.ASC.name()) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(pageNo, pageSize, sort);
        Page<Product> posts = productRepository.findAll(pageable);
        List<Product> listOfProducts = posts.getContent();
        List<ProductDto> content = listOfProducts.stream()
                .map(ProductMapper::mapToProductDto)
                .collect(Collectors.toList());
        ProductResponse productResponse = new ProductResponse();
        productResponse.setContent(content);
        productResponse.setPageNo(posts.getNumber());
        productResponse.setPageSize(posts.getSize());
        productResponse.setTotalElements(posts.getTotalElements());
        productResponse.setTotalPages(posts.getTotalPages());
        productResponse.setLast(posts.isLast());
        return productResponse;
    }

    @Override
    public ProductDto addProduct(String productJson, MultipartFile[] images) throws IOException {
        JSONObject productJsonObject = new JSONObject(productJson);
        Product product = new Product();
        product.setName(productJsonObject.optString("name", ""));
        product.setCode(productJsonObject.optInt("code", 0));
        product.setPackingNo(productJsonObject.optString("packingNo", ""));
        product.setGstNo(productJsonObject.optString("gstNo", ""));
        product.setHsnCode(productJsonObject.optString("hsnCode", ""));
        product.setManufactureDate(LocalDate.parse(productJsonObject.getString("manufactureDate")));
        product.setManufactureTime(LocalTime.parse(productJsonObject.getString("manufactureTime")));
        product.setContent(productJsonObject.optString("content", ""));
        product.setBatchCode(productJsonObject.optString("batchCode", ""));
        product.setExpiryDate(LocalDate.parse(productJsonObject.getString("expiryDate")));
        product.setBatchNo(productJsonObject.optString("batchNo", ""));
        product.setBasePrice(BigDecimal.valueOf(productJsonObject.optFloat("basePrice", 0f)));
        product.setDiscountedPrice(BigDecimal.valueOf(productJsonObject.optFloat("discountedPrice", 0f)));
        product.setStockQuantity(productJsonObject.optInt("stockQuantity", 0));
        product.setDiscountPercentage(productJsonObject.optFloat("discountPercentage", 0f));
        product.setDescription(productJsonObject.optString("description", ""));

        ProductCategory productCategory = productCategoryRepository.findById(productJsonObject.optLong("categoryId", 0)).orElse(null);
        if (productCategory != null) {
            product.setProductCategory(productCategory);
        }

        ProductSubCategory productSubCategory = productSubCategoryRepository.findById(productJsonObject.optLong("subCategoryId", 0)).orElse(null);
        if (productSubCategory != null) {
            product.setProductSubCategory(productSubCategory);
        }

        User seller = userRepository.findById(productJsonObject.optString("sellerMobile", "0")).orElse(null);
        if (seller != null) {
            product.setSeller(seller);
        }
        if (productJsonObject.has("name") && (productJsonObject.getString("name") != null && !productJsonObject.getString("name").trim().isEmpty())) {
            String slug = generateUniqueSlug(productJsonObject.getString("name"), productRepository);
            product.setSlug(slug);
        }

        Set<String> imageUrls = new HashSet<>();
        for (MultipartFile currentProductImage : images) {
            String uploadedUrl = uploadFileToS3(convertMultiPartToFile(currentProductImage), currentProductImage.getOriginalFilename());
            imageUrls.add(uploadedUrl);
        }
        product.setImageUrls(imageUrls);
        Product savedProduct = productRepository.save(product);
        return ProductMapper.mapToProductDto(savedProduct);
    }

    @Override
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId).orElseThrow(() ->
                new ResourceNotFoundException("Product not found."));
        Set<String> imagesToBeDelete = product.getImageUrls();
        imagesToBeDelete.forEach(this::deleteFileFromS3);
        productRepository.delete(product);
    }

    @Override
    public List<ProductWithCategoryDto> getProductsByLocation(Double userLat, Double userLng) {
        User nearestSeller = getNearestSeller(userLat, userLng);
        List<Product> products = productRepository.findBySellerMobile(nearestSeller.getMobile());
        Map<String, List<ProductDto>> groupedByCategory = products.stream()
                .collect(Collectors.groupingBy(
                        product -> product.getProductCategory().getName(),
                        Collectors.mapping(ProductMapper::mapToProductDto, Collectors.toList())
                ));
        return groupedByCategory.entrySet().stream()
                .map(entry -> new ProductWithCategoryDto(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }

    @Override
    public ProductCategoryDto addProductCategory(String productCategory) {
        ProductCategory productCategoryModel = new ProductCategory();
        productCategoryModel.setName(productCategory);
        ProductCategory savedCategory = productCategoryRepository.save(productCategoryModel);
        ProductCategoryDto productCategoryDto = new ProductCategoryDto();
        productCategoryDto.setId(savedCategory.getId());
        productCategoryDto.setName(savedCategory.getName());
        productCategoryDto.setCreatedAt(savedCategory.getCreatedAt());
        return productCategoryDto;
    }

    @Override
    public ProductDto getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug).orElseThrow(
                () -> new ResourceNotFoundException("Product Not Found")
        );
        return ProductMapper.mapToProductDto(product);
    }

    @Override
    public ProductSubCategoryDto addProductSubCategory(String productSubCategory) {
        ProductSubCategory productSubCategoryModel = new ProductSubCategory();
        productSubCategoryModel.setName(productSubCategory);
        ProductSubCategory savedSubCategory = productSubCategoryRepository.save(productSubCategoryModel);
        ProductSubCategoryDto productSubCategoryDto = new ProductSubCategoryDto();
        productSubCategoryDto.setId(savedSubCategory.getId());
        productSubCategoryDto.setName(savedSubCategory.getName());
        productSubCategoryDto.setCreatedAt(savedSubCategory.getCreatedAt());
        return productSubCategoryDto;
    }

    private User getNearestSeller(Double userLat, Double userLng) {
        List<User> allSellers = userRepository.findAll();
        return allSellers.stream()
                .filter(seller -> seller.getLatitude() != null && seller.getLongitude() != null)
                .min(Comparator.comparingDouble(seller ->
                        GeoUtils.haversine(userLat, userLng, seller.getLatitude(), seller.getLongitude())))
                .orElseThrow(() -> new ResourceNotFoundException("No seller found near you."));
    }

    private File convertMultiPartToFile(MultipartFile file) {
        File convertedFile = new File(Objects.requireNonNull(file.getOriginalFilename()));
        try (FileOutputStream fos = new FileOutputStream(convertedFile)) {
            fos.write(file.getBytes());
        } catch (IOException ioException) {
            LOGGER.error("Error while converting multipartFile to file : {}", ioException.getMessage(), ioException);
        }
        return convertedFile;
    }

    private String uploadFileToS3(File file, String fileName) {
        PutObjectResult result = s3Client.putObject(new PutObjectRequest(bucketName, fileName, file));
        System.out.println(result);
        return "https://" + bucketName + ".s3.amazonaws.com/" + fileName;
    }

    public void deleteFileFromS3(String fileName) {
        s3Client.deleteObject(new DeleteObjectRequest(bucketName, fileName));
    }

    private String generateUniqueSlug(String name, ProductRepository productRepository) {
        String baseSlug = generateSlug(name);
        String uniqueSlug = baseSlug;
        int counter = 1;
        while (productRepository.existsBySlug(uniqueSlug)) {
            uniqueSlug = baseSlug + "-" + counter;
            counter++;
        }
        return uniqueSlug;
    }

    private String generateSlug(String input) {
        // remove special characters
        // replace spaces with hyphens
        // remove multiple dashes
        return input.trim().toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")  // remove special characters
                .replaceAll("\\s+", "-")         // replace spaces with hyphens
                .replaceAll("-{2,}", "-");
    }
}
