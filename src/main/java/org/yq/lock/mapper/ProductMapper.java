package org.yq.lock.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.yq.lock.entity.Product;
import java.util.List;

@Mapper
public interface ProductMapper {

    /**
     * 插入产品
     * @param product 产品对象
     * @return 受影响的行数
     */
    int insertProduct(Product product);

    /**
     * 根据ID查询产品
     * @param id 产品ID
     * @return 产品对象
     */
    Product selectProductById(Long id);


    Product selectProductforUpdate(Long id);

    /**
     * 查询所有产品
     * @return 产品列表
     */
    List<Product> selectAllProducts();

    /**
     * 更新产品
     * @param product 产品对象
     * @return 受影响的行数
     */
    int updateProduct(Product product);

    /**
     * 根据ID删除产品
     * @param id 产品ID
     * @return 受影响的行数
     */
    int deleteProductById(Long id);

    int sellProduct(Product product);

    /**
     * 悲观锁扣减库存
     * @param product
     */
    void sellProduct1(Product product);


}
