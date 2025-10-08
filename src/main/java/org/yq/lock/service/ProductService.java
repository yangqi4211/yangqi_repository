package org.yq.lock.service;

import org.springframework.transaction.annotation.Transactional;
import org.yq.lock.entity.Product;

public interface ProductService {
    Product selectProductById(Product product);

    void updateProductById(Product product);

    void sellProduct(Product product);

    void sellProduct1(Product product);

    @Transactional
    void sellProduct2(Product product) throws InterruptedException;

    void sellProduct3(Product product);

    void sellProduct4(Product product);
}
