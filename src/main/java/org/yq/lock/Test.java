package org.yq.lock;

import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.*;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CountDownLatch;

/**
 * @author :杨琦
 * @date : 2025/10/10 9:12
 */
@Slf4j
public class Test implements Watcher{

    public static final String ZK_HOST = "192.168.124.34:2181";


    private static CountDownLatch countDownLatch = new CountDownLatch(1);

    public static void main(String [] args) throws IOException, InterruptedException, KeeperException {
        /**
         * 1、 链接字符串
         */
        ZooKeeper zooKeeper = new ZooKeeper(ZK_HOST, 5000, new Test());

        countDownLatch.await();

        /*// 2. 创建节点
        zooKeeper.create("/test", "aaa".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);

        // 3. 设置节点内容
        zooKeeper.setData("/test", "bbb".getBytes(), -1);

        zooKeeper.create("/test/1", "aaa".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
        zooKeeper.create("/test/2", "aaa".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
        zooKeeper.create("/test/3", "aaa".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
        zooKeeper.create("/test/4", "aaa".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);*/
        // 5. 获取子节点
        List<String> childrens = zooKeeper.getChildren("/test", false);
        log.info("childrens: {}", childrens);

       for (String child : childrens) {
            zooKeeper.delete("/test/" + child, -1);
        }

        // 4. 节点删除
        zooKeeper.delete("/test", -1);

        Thread.sleep(Integer.MAX_VALUE);

    }

    @Override
    public void process(WatchedEvent event) {
        if (event.getState() == Event.KeeperState.SyncConnected) {
            log.info("--------------------------> 已连接");
            countDownLatch.countDown();
        }
    }
}
