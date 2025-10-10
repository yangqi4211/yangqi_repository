package org.yq.lock.service.impl;

import org.apache.zookeeper.KeeperException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yq.lock.entity.Product;
import org.yq.lock.factory.DistributedLockFactory;
import org.yq.lock.mapper.ProductMapper;
import org.yq.lock.service.ProductService;

import java.io.IOException;
import java.util.Optional;
import java.util.concurrent.locks.Lock;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductMapper productMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private DistributedLockFactory lockFactory;

    @Override
    public Product selectProductById(Product product) {
        return productMapper.selectProductById(product.getId());

    }

    @Override
    public void updateProductById(Product product) {
        productMapper.updateProduct(product);
    }

    @Override
    public void sellProduct(Product product) {
        productMapper.sellProduct(product);
    }

    /**
     * 悲观锁测试
     *
     * @param product 产品
     */
    @Override
    @Transactional
    public void sellProduct1(Product product) {
        // 查询数据库数量
        Product product1 = productMapper.selectProductforUpdate(product.getId());
        System.out.println("查询数据库数量:" + product1.getStockQuantity());
        if (product1.getStockQuantity() > 0) {
            productMapper.sellProduct1(product1);
        }
    }

    /**
     * 乐观锁
     * 不容易实现,高并发下性能极其的低
     *
     * @param product 产品
     */
    @Override
    //@Transactional
    public void sellProduct2(Product product) {
        // 查询数据库数量
        Product product1 = productMapper.selectProductById(product.getId());
        if (product1.getStockQuantity() > 0) {
            int i = productMapper.sellProduct(product1);
            if (i > 0) {
                System.out.println("查询数据库数量:" + product1.getStockQuantity());
            } else {
                this.sellProduct2(product);
            }
        }
    }

    /**
     * redis setnx 分布式处理
     * 不容易实现,高并发下性能极其的低
     *
     * @param product 产品
     */
    @Override
    public void sellProduct3(Product product) {
        // 加锁
        Boolean lock = redisTemplate.opsForValue().setIfAbsent("stock", "111");
        //重试递归
        if (!lock) {
            try {
                Thread.sleep(50);
                this.sellProduct3(product);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } else {
            // 1.查询库存信息
            try {
                String stock = redisTemplate.opsForValue().get("stock1");
                // 2.判断库存是否充足
                if (Optional.ofNullable(stock).isPresent() && Integer.parseInt(stock) > 0) {
                    // 3.扣减库存
                    redisTemplate.opsForValue().decrement("stock1");
                    int st = Integer.parseInt(stock);
                    redisTemplate.opsForValue().set("stock1", String.valueOf(--st));
                }
            } catch (NumberFormatException e) {
                throw new RuntimeException(e);
            } finally {
                // 解锁
                redisTemplate.delete("stock");
            }
        }

    }

    /**
     * redis 手写分布式锁
     * 不容易实现,高并发下性能极其的低
     *
     * @param product 产品
     */
    @Override
    public void sellProduct4(Product product) throws KeeperException, InterruptedException, IOException {
        // 加锁
        Lock redisLock = lockFactory.getDistributedLock(DistributedLockFactory.REDIS_LOCK);
        redisLock.lock();
        // 1.查询库存信息
        try {
            String stock = redisTemplate.opsForValue().get("stock1");
            // 2.判断库存是否充足
            if (Optional.ofNullable(stock).isPresent() && Integer.parseInt(stock) > 0) {
                // 3.扣减库存
                redisTemplate.opsForValue().decrement("stock1");
                int st = Integer.parseInt(stock);
                redisTemplate.opsForValue().set("stock1", String.valueOf(--st));
            }
        } finally {
            // 解锁
            redisLock.unlock();
        }

    }

    @Override
    public void sellProduct5(Product product) throws KeeperException, InterruptedException, IOException {
        // 加锁
        Lock zk = lockFactory.getDistributedLock(DistributedLockFactory.ZOOKEEPER_LOCK);
        zk.lock();
        // 1.查询库存信息
        try {
            String stock = redisTemplate.opsForValue().get("stock1");
            // 2.判断库存是否充足
            if (Optional.ofNullable(stock).isPresent() && Integer.parseInt(stock) > 0) {
                // 3.扣减库存
                redisTemplate.opsForValue().decrement("stock1");
                int st = Integer.parseInt(stock);
                redisTemplate.opsForValue().set("stock1", String.valueOf(--st));
            }
        } finally {
            // 解锁
            zk.unlock();
        }
    }
}
