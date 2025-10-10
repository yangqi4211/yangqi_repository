package org.yq.lock.service;

import org.apache.zookeeper.KeeperException;
import org.springframework.transaction.annotation.Transactional;
import org.yq.lock.entity.Product;

import java.io.IOException;

public interface ProductService {
    Product selectProductById(Product product);

    void updateProductById(Product product);

    void sellProduct(Product product);

    void sellProduct1(Product product);

    @Transactional
    void sellProduct2(Product product) throws InterruptedException;

    void sellProduct3(Product product);

    void sellProduct4(Product product) throws KeeperException, InterruptedException, IOException;

    void sellProduct5(Product product) throws KeeperException, InterruptedException, IOException;
}
