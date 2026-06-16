package com.shopsphere.catalog.service;

import com.shopsphere.catalog.entity.Category;
import com.shopsphere.catalog.entity.Product;
import com.shopsphere.catalog.repository.CategoryRepository;
import com.shopsphere.catalog.repository.ProductRepository;
import com.shopsphere.common.dto.CategoryDTO;
import com.shopsphere.common.dto.ProductDTO;
import com.shopsphere.catalog.entity.Review;
import com.shopsphere.catalog.entity.Wishlist;
import com.shopsphere.catalog.repository.ReviewRepository;
import com.shopsphere.catalog.repository.WishlistRepository;
import com.shopsphere.common.dto.CreateProductRequest;
import com.shopsphere.common.dto.CreateCategoryRequest;
import com.shopsphere.common.dto.ReviewDTO;
import com.shopsphere.common.dto.ReviewRequest;
import com.shopsphere.common.dto.WishlistDTO;
import com.shopsphere.common.dto.WishlistRequest;
import com.shopsphere.common.exception.ResourceNotFoundException;
import com.shopsphere.common.exception.BadRequestException;
import com.shopsphere.common.message.StockLowAlertMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.shopsphere.common.constants.AppConstants.LOW_STOCK_THRESHOLD;
import com.shopsphere.common.constants.RabbitMQConstants;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ReviewRepository reviewRepository;
    private final WishlistRepository wishlistRepository;
    private final RabbitTemplate rabbitTemplate;

    public Page<ProductDTO> getAllProducts(Pageable pageable) {
        return productRepository.findByIsActiveTrue(pageable).map(this::mapToDTO);
    }

    @Cacheable(value = "product", key = "#id")
    public ProductDTO getProductById(Long id) {
        return productRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }

    public List<ProductDTO> getFeaturedProducts() {
        return productRepository.findByIsFeaturedTrueAndIsActiveTrue().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findByIsActiveTrue().stream()
                .map(this::mapCategoryToDTO)
                .collect(Collectors.toList());
    }

    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryIdAndIsActiveTrue(categoryId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Page<ProductDTO> searchProducts(String query, Pageable pageable) {
        String trimmedQuery = query == null ? "" : query.trim();
        return productRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(trimmedQuery, pageable).map(this::mapToDTO);
    }

    public List<CategoryDTO> searchCategories(String query) {
        String trimmedQuery = query == null ? "" : query.trim();
        return categoryRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(trimmedQuery).stream()
                .map(this::mapCategoryToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = { "products", "product" }, allEntries = true)
    public ProductDTO createProduct(CreateProductRequest dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .price(dto.getPrice() != null ? BigDecimal.valueOf(dto.getPrice()) : null)
                .originalPrice(dto.getOriginalPrice() != null ? BigDecimal.valueOf(dto.getOriginalPrice()) : null)
                .stockQuantity(dto.getStockQuantity())
                .imageUrl(dto.getImageUrl())
                .categoryId(category.getId())
                .isFeatured(dto.isFeatured())
                .isActive(dto.isActive())
                .build();

        product = productRepository.save(product);

        if (product.getStockQuantity() < LOW_STOCK_THRESHOLD) {
            triggerLowStockAlert(product);
        }

        return mapToDTO(product);
    }

    @Transactional
    @CacheEvict(value = { "products", "product" }, allEntries = true)
    public ProductDTO updateProduct(Long id, CreateProductRequest dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setPrice(dto.getPrice() != null ? BigDecimal.valueOf(dto.getPrice()) : null);
        product.setOriginalPrice(dto.getOriginalPrice() != null ? BigDecimal.valueOf(dto.getOriginalPrice()) : null);
        product.setStockQuantity(dto.getStockQuantity());
        product.setImageUrl(dto.getImageUrl());
        product.setActive(dto.isActive());
        
        if (dto.getCategoryId() != null && !dto.getCategoryId().equals(product.getCategoryId())) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            product.setCategoryId(category.getId());
        }
        product.setFeatured(dto.isFeatured());

        product = productRepository.save(product);
        if (product.getStockQuantity() < LOW_STOCK_THRESHOLD) {
            triggerLowStockAlert(product);
        }

        return mapToDTO(product);
    }

    @Transactional
    @CacheEvict(value = { "products", "product" }, allEntries = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        product.setActive(false); // Soft delete
        productRepository.save(product);
    }

    @Transactional
    public CategoryDTO createCategory(CreateCategoryRequest dto) {
        Category category = Category.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .imageUrl(dto.getImageUrl())
                .isActive(dto.isActive())
                .build();
        return mapCategoryToDTO(categoryRepository.save(category));
    }

    @Transactional
    public CategoryDTO updateCategory(Long id, CreateCategoryRequest dto) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setName(dto.getName());
        category.setDescription(dto.getDescription());
        category.setImageUrl(dto.getImageUrl());
        category.setActive(dto.isActive());
        return mapCategoryToDTO(categoryRepository.save(category));
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        category.setActive(false); // Soft delete
        categoryRepository.save(category);
    }

    @Transactional
    @CacheEvict(value = { "products", "product" }, allEntries = true)
    public void updateStock(Long id, int quantity) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        
        int oldStock = product.getStockQuantity();
        int newStock = oldStock + quantity;
        
        product.setStockQuantity(newStock);
        productRepository.save(product);

        if (oldStock >= LOW_STOCK_THRESHOLD && newStock < LOW_STOCK_THRESHOLD) {
            triggerLowStockAlert(product);
        }
        if (oldStock < LOW_STOCK_THRESHOLD && newStock >= LOW_STOCK_THRESHOLD) {
            triggerStockRestocked(product);
        }
    }

    private void triggerLowStockAlert(Product product) {
        StockLowAlertMessage alert = StockLowAlertMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .productId(product.getId())
                .productName(product.getName())
                .currentStock(product.getStockQuantity())
                .threshold(LOW_STOCK_THRESHOLD)
                .detectedAt(LocalDateTime.now())
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConstants.CATALOG_EXCHANGE, RabbitMQConstants.ROUTING_STOCK_LOW, alert);
    }

    private void triggerStockRestocked(Product product) {
        com.shopsphere.common.message.StockRestockedMessage msg = com.shopsphere.common.message.StockRestockedMessage.builder()
                .messageId(UUID.randomUUID().toString())
                .productId(product.getId())
                .currentStock(product.getStockQuantity())
                .restockedAt(LocalDateTime.now())
                .build();
        rabbitTemplate.convertAndSend(RabbitMQConstants.CATALOG_EXCHANGE, RabbitMQConstants.ROUTING_STOCK_RESTOCKED, msg);
    }

    @CacheEvict(value = { "products", "product" }, allEntries = true)
    public void increaseStock(Long id, int quantity) {
        updateStock(id, quantity);
    }

    // --- Reviews ---

    @Transactional
    public ReviewDTO addReview(Long userId, Long productId, ReviewRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (request.getRating() < 1 || request.getRating() > 5) {
            throw new BadRequestException("Rating must be between 1 and 5");
        }

        Review review = Review.builder()
                .productId(productId)
                .userId(userId)
                .userName(request.getUserName())
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        return mapReviewToDTO(reviewRepository.save(review));
    }

    public List<ReviewDTO> getReviews(Long productId) {
        return reviewRepository.findByProductIdOrderByCreatedAtDesc(productId).stream()
                .map(this::mapReviewToDTO)
                .collect(Collectors.toList());
    }

    private ReviewDTO mapReviewToDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .productId(review.getProductId())
                .userId(review.getUserId())
                .userName(review.getUserName())
                .rating(review.getRating())
                .comment(review.getComment())
                .createdAt(review.getCreatedAt())
                .build();
    }

    // --- Wishlist ---

    public List<WishlistDTO> getWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId).stream()
                .map(this::mapWishlistToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public WishlistDTO addToWishlist(Long userId, WishlistRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        Wishlist wishlist = wishlistRepository.findByUserIdAndProductId(userId, product.getId())
                .orElseGet(() -> Wishlist.builder()
                        .userId(userId)
                        .productId(product.getId())
                        .build());

        return mapWishlistToDTO(wishlistRepository.save(wishlist));
    }

    @Transactional
    public void removeFromWishlist(Long userId, Long id) {
        Wishlist wishlist = wishlistRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found"));

        if (!wishlist.getUserId().equals(userId)) {
            throw new BadRequestException("Unauthorized");
        }

        wishlistRepository.delete(wishlist);
    }

    private WishlistDTO mapWishlistToDTO(Wishlist wishlist) {
        Product product = productRepository.findById(wishlist.getProductId()).orElse(null);
        ProductDTO productDTO = product != null ? mapToDTO(product) : null;
        
        return WishlistDTO.builder()
                .id(wishlist.getId())
                .userId(wishlist.getUserId())
                .productId(wishlist.getProductId())
                .product(productDTO)
                .addedAt(wishlist.getAddedAt())
                .build();
    }

    private ProductDTO mapToDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .originalPrice(product.getOriginalPrice())
                .stockQuantity(product.getStockQuantity())
                .imageUrl(product.getImageUrl())
                .categoryId(product.getCategoryId())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .isFeatured(product.isFeatured())
                .isActive(product.isActive())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }

    private CategoryDTO mapCategoryToDTO(Category category) {
        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .isActive(category.isActive())
                .createdAt(category.getCreatedAt())
                .build();
    }
}
