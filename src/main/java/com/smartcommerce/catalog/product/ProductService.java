package com.smartcommerce.catalog.product;

import com.smartcommerce.catalog.api.ApiException;
import com.smartcommerce.catalog.category.Category;
import com.smartcommerce.catalog.category.CategoryRepository;
import com.smartcommerce.catalog.category.CategoryResponse;
import com.smartcommerce.catalog.category.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return products.findAll().stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse find(long id) {
        return ProductResponse.from(get(id));
    }

    public ProductResponse create(ProductRequest request) {
        String sku = request.sku().trim();
        if (products.existsBySkuIgnoreCase(sku)) {
            throw new ApiException(HttpStatus.CONFLICT, "Product SKU already exists");
        }
        return ProductResponse.from(products.save(new Product(
                request.name().trim(),
                CategoryService.clean(request.description()),
                request.price(),
                sku,
                category(request.categoryId())
        )));
    }

    public ProductResponse update(long id, ProductRequest request) {
        Product product = get(id);
        String sku = request.sku().trim();
        products.findBySkuIgnoreCase(sku)
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Product SKU already exists");
                });
        product.update(
                request.name().trim(),
                CategoryService.clean(request.description()),
                request.price(),
                sku,
                category(request.categoryId())
        );
        return ProductResponse.from(product);
    }

    public void delete(long id) {
        products.delete(get(id));
    }

    private Product get(long id) {
        return products.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private Category category(long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Category does not exist"));
    }
}
