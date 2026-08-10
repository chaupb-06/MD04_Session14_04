package ra.productservice.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ra.productservice.model.entity.Product;
import ra.productservice.repository.ProductRepository;
import ra.productservice.service.ProductService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public Product createProduct(Product product) {
        Product p = Product.builder()
                .productName(product.getProductName())
                .price(product.getPrice())
                .stock(product.getStock())
                .build();
        return productRepository.save(p);
    }

    @Override
    public List<Product> findAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public void deleteProduct(String productId) {
        if (productRepository.findById(productId).isEmpty()) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(productId);
    }
}
