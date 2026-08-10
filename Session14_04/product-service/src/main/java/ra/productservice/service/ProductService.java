package ra.productservice.service;

import ra.productservice.model.entity.Product;

import java.util.List;

public interface ProductService {
    Product createProduct(Product product);
    List<Product> findAllProducts();
    void deleteProduct(String productId);
}
