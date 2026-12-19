package com.smartcommerce.catalog.category;

import com.smartcommerce.catalog.api.ApiException;
import com.smartcommerce.catalog.product.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categories;
    private final ProductRepository products;

    public CategoryService(CategoryRepository categories, ProductRepository products) {
        this.categories = categories;
        this.products = products;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categories.findAll().stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse find(long id) {
        return CategoryResponse.from(get(id));
    }

    public CategoryResponse create(CategoryRequest request) {
        if (categories.existsByNameIgnoreCase(request.name().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "Category name already exists");
        }
        return CategoryResponse.from(categories.save(
                new Category(request.name().trim(), clean(request.description()))
        ));
    }

    public CategoryResponse update(long id, CategoryRequest request) {
        Category category = get(id);
        categories.findByNameIgnoreCase(request.name().trim())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ApiException(HttpStatus.CONFLICT, "Category name already exists");
                });
        category.update(request.name().trim(), clean(request.description()));
        return CategoryResponse.from(category);
    }

    public void delete(long id) {
        Category category = get(id);
        if (products.existsByCategoryId(id)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Category is assigned to products and cannot be deleted"
            );
        }
        categories.delete(category);
    }

    private Category get(long id) {
        return categories.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    public static String clean(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
