package com.shopsphere.catalog.controller;

import com.shopsphere.catalog.service.ProductService;
import com.shopsphere.common.dto.ApiResponse;
import com.shopsphere.common.dto.CategoryDTO;
import com.shopsphere.common.dto.PagedResponse;
import com.shopsphere.common.dto.ProductDTO;
import com.shopsphere.common.dto.CreateProductRequest;
import com.shopsphere.common.dto.CreateCategoryRequest;
import com.shopsphere.common.dto.ReviewDTO;
import com.shopsphere.common.dto.ReviewRequest;
import com.shopsphere.common.dto.WishlistDTO;
import com.shopsphere.common.dto.WishlistRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.shopsphere.common.constants.AppConstants.MAX_PAGE_SIZE;

@RestController
@RequestMapping("/catalog")
@RequiredArgsConstructor
@Tag(name = "Catalog Controller", description = "Endpoints for managing products and categories")
public class CatalogController {

    private final ProductService productService;

    // Public Endpoints
    
    @GetMapping("/products")
    @Operation(summary = "Get all products", description = "Retrieve a paginated list of all active products")
    public ResponseEntity<ApiResponse<PagedResponse<ProductDTO>>> getAllProducts(
            @Parameter(description = "Page number (0-indexed)", example = "0") 
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "12") 
            @RequestParam(name = "size", defaultValue = "12") int size,
            @Parameter(description = "Sort parameter (field,direction)", example = "price,asc")
            @RequestParam(name = "sort", defaultValue = "id,asc") String sort) {
        
        size = Math.min(size, MAX_PAGE_SIZE);
        String[] sortParams = sort.split(",");
        org.springframework.data.domain.Sort sortObj = org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.fromString(sortParams[1]), sortParams[0]);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        Page<ProductDTO> productPage = productService.getAllProducts(pageable);
        
        PagedResponse<ProductDTO> pagedResponse = PagedResponse.<ProductDTO>builder()
                .content(productPage.getContent())
                .pageNumber(productPage.getNumber())
                .pageSize(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .isLast(productPage.isLast())
                .build();
                
        return ResponseEntity.ok(ApiResponse.success(pagedResponse, "Fetched products"));
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Get product by ID", description = "Retrieve detailed information about a specific product")
    public ResponseEntity<ApiResponse<ProductDTO>> getProductById(
            @Parameter(description = "ID of the product", example = "1") 
            @PathVariable(name = "id") Long id) {
        ProductDTO product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product, "Fetched product"));
    }

    @GetMapping("/featured")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getFeaturedProducts() {
        return ResponseEntity.ok(ApiResponse.success(productService.getFeaturedProducts(), "Fetched featured products"));
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> getCategories() {
        return ResponseEntity.ok(ApiResponse.success(productService.getAllCategories(), "Fetched categories"));
    }

    @GetMapping("/products/search")
    @Operation(summary = "Search products", description = "Searching products by name or description")
    public ResponseEntity<ApiResponse<PagedResponse<ProductDTO>>> searchProducts(
            @Parameter(description = "Search query", example = "Laptop") 
            @RequestParam(name = "q") String q,
            @Parameter(description = "Page number", example = "0")
            @RequestParam(name = "page", defaultValue = "0") int page,
            @Parameter(description = "Page size", example = "12")
            @RequestParam(name = "size", defaultValue = "12") int size,
            @Parameter(description = "Sort parameter", example = "price,asc")
            @RequestParam(name = "sort", defaultValue = "id,asc") String sort) {
        
        size = Math.min(size, MAX_PAGE_SIZE);
        String[] sortParams = sort.split(",");
        org.springframework.data.domain.Sort sortObj = org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.fromString(sortParams[1]), sortParams[0]);
        Pageable pageable = PageRequest.of(page, size, sortObj);
        Page<ProductDTO> productPage = productService.searchProducts(q, pageable);
        
        PagedResponse<ProductDTO> pagedResponse = PagedResponse.<ProductDTO>builder()
                .content(productPage.getContent())
                .pageNumber(productPage.getNumber())
                .pageSize(productPage.getSize())
                .totalElements(productPage.getTotalElements())
                .totalPages(productPage.getTotalPages())
                .isLast(productPage.isLast())
                .build();
                
        return ResponseEntity.ok(ApiResponse.success(pagedResponse, "Search results for products"));
    }

    @GetMapping("/categories/search")
    @Operation(summary = "Search categories", description = "Search categories by name")
    public ResponseEntity<ApiResponse<List<CategoryDTO>>> searchCategories(
            @Parameter(description = "Search query", example = "Electronics")
            @RequestParam(name = "q") String q) {
        return ResponseEntity.ok(ApiResponse.success(productService.searchCategories(q), "Search results for categories"));
    }

    @GetMapping("/categories/{id}/products")
    @Operation(summary = "Get products by category", description = "Retrieve all products within a specific category")
    public ResponseEntity<ApiResponse<List<ProductDTO>>> getProductsByCategory(
            @Parameter(description = "Category ID", example = "1")
            @PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getProductsByCategory(id), "Fetched products by category"));
    }

    // Reviews Endpoints
    @PostMapping("/products/{id}/reviews")
    @Operation(summary = "Add a review", description = "Add a review for a product")
    public ResponseEntity<ApiResponse<ReviewDTO>> addReview(
            @RequestHeader(name = "X-User-Id") Long userId,
            @PathVariable(name = "id") Long id,
            @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(ApiResponse.success(productService.addReview(userId, id, request), "Review added"));
    }

    @GetMapping("/products/{id}/reviews")
    @Operation(summary = "Get reviews", description = "Get reviews for a product")
    public ResponseEntity<ApiResponse<List<ReviewDTO>>> getReviews(
            @PathVariable(name = "id") Long id) {
        return ResponseEntity.ok(ApiResponse.success(productService.getReviews(id), "Reviews fetched"));
    }

    // Wishlist Endpoints
    @GetMapping("/wishlist")
    @Operation(summary = "Get wishlist", description = "Get authenticated user's wishlist")
    public ResponseEntity<ApiResponse<List<WishlistDTO>>> getWishlist(
            @RequestHeader(name = "X-User-Id") Long userId) {
        return ResponseEntity.ok(ApiResponse.success(productService.getWishlist(userId), "Wishlist fetched"));
    }

    @PostMapping("/wishlist")
    @Operation(summary = "Add to wishlist", description = "Add a product to wishlist")
    public ResponseEntity<ApiResponse<WishlistDTO>> addToWishlist(
            @RequestHeader(name = "X-User-Id") Long userId,
            @RequestBody WishlistRequest request) {
        return ResponseEntity.ok(ApiResponse.success(productService.addToWishlist(userId, request), "Added to wishlist"));
    }

    @DeleteMapping("/wishlist/{id}")
    @Operation(summary = "Remove from wishlist", description = "Remove an item from wishlist")
    public ResponseEntity<ApiResponse<Void>> removeFromWishlist(
            @RequestHeader(name = "X-User-Id") Long userId,
            @PathVariable(name = "id") Long id) {
        productService.removeFromWishlist(userId, id);
        return ResponseEntity.ok(ApiResponse.success(null, "Removed from wishlist"));
    }

    // Admin Endpoints
    
    @PostMapping("/admin/products")
    public ResponseEntity<ApiResponse<ProductDTO>> createProduct(@RequestBody CreateProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success(productService.createProduct(request), "Created product"));
    }

    @PutMapping("/admin/products/{id}")
    public ResponseEntity<ApiResponse<ProductDTO>> updateProduct(@PathVariable Long id, @RequestBody CreateProductRequest request) {
        return ResponseEntity.ok(ApiResponse.success(productService.updateProduct(id, request), "Updated product"));
    }

    @DeleteMapping("/admin/products/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Deleted product"));
    }

    @PostMapping("/admin/categories")
    public ResponseEntity<ApiResponse<CategoryDTO>> createCategory(@RequestBody CreateCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(productService.createCategory(request), "Created category"));
    }

    @PutMapping("/admin/categories/{id}")
    public ResponseEntity<ApiResponse<CategoryDTO>> updateCategory(@PathVariable Long id, @RequestBody CreateCategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(productService.updateCategory(id, request), "Updated category"));
    }

    @DeleteMapping("/admin/categories/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        productService.deleteCategory(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Deleted category"));
    }

    @PutMapping("/products/{id}/increase-stock")
    @Operation(summary = "Increase product stock", description = "Increase the available stock for a product (e.g. on order cancellation)")
    public ResponseEntity<ApiResponse<Void>> increaseStock(
            @Parameter(description = "Product ID", example = "1")
            @PathVariable(name = "id") Long id, 
            @Parameter(description = "Quantity to increase", example = "5")
            @RequestParam(name = "quantity") int quantity) {
        productService.increaseStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.success(null, "Stock increased successfully"));
    }
    
    @PutMapping("/products/{id}/reduce-stock")
    @Operation(summary = "Reduce product stock", description = "Reduce the available stock for a product after an order")
    public ResponseEntity<ApiResponse<Void>> reduceStock(
            @Parameter(description = "Product ID", example = "1")
            @PathVariable(name = "id") Long id, 
            @Parameter(description = "Quantity to reduce", example = "2")
            @RequestParam(name = "quantity") int quantity) {
        productService.updateStock(id, -quantity);
        return ResponseEntity.ok(ApiResponse.success(null, "Stock reduced successfully"));
    }
    
    @GetMapping("/products/{id}/stock-check")
    @Operation(summary = "Check product stock", description = "Verify if a product has the requested quantity available")
    public ResponseEntity<ApiResponse<Boolean>> checkStock(
            @Parameter(description = "Product ID", example = "1")
            @PathVariable(name = "id") Long id, 
            @Parameter(description = "Quantity to check", example = "1")
            @RequestParam(name = "quantity") int quantity) {
        ProductDTO product = productService.getProductById(id);
        boolean hasStock = product.getStockQuantity() >= quantity;
        return ResponseEntity.ok(ApiResponse.success(hasStock, "Stock check complete"));
    }
}
