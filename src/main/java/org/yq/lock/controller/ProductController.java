package org.yq.lock.controller;

import org.apache.zookeeper.KeeperException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.yq.lock.entity.Product;
import org.yq.lock.service.ProductService;

import java.io.IOException;

@RestController
@RequestMapping("/product/lock")
public class ProductController {

    @Autowired
    private ProductService productService;

    /**
     * @RequestParam 和 @PathVariable http://localhost:8080/demo/123?name=suki_rong
     * @RequestBody
     */
    @RequestMapping(value = "/sell", method = RequestMethod.POST)
    public String sell(@RequestParam(name = "productId") Integer productId) throws InterruptedException, KeeperException, IOException {
        Product product = new Product();
        product.setId((long) productId);
        productService.sellProduct5(product);
        return "卖出成功产品id:" + productId;
    }

    @GetMapping("/hello")
    public String hello() {
        productService.sellProduct3(new Product());
        return "卖出成功产品id:";
    }

}
