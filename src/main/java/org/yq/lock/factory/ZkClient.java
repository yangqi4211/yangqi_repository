package org.yq.lock.factory;

import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;

/**
 * @author :杨琦
 * @date : 2025/10/9 22:40
 */
@Slf4j
@Component
public class ZkClient {
    // zk客户端连接
    private ZooKeeper zooKeeper;

    /**
     * 初始化zk连接
     * 项目启动时初始化zk连接
     */
    @PostConstruct
    public void init() throws IOException, InterruptedException, KeeperException {
        // zk连接
        CountDownLatch connectLatch = new CountDownLatch(1);
        //获取连接
        zooKeeper = new ZooKeeper("192.168.124.34:2181", 5000,
                new Watcher() {
                    @Override
                    public void process(WatchedEvent event) {

                        if (event.getState() == Event.KeeperState.SyncConnected) {
                            log.info("--------------------------> 已连接");
                            connectLatch.countDown();
                        } else if (event.getState() == Event.KeeperState.Disconnected) {
                            log.warn("ZooKeeper连接断开");
                        } else if (event.getState() == Event.KeeperState.Expired) {
                            log.error("ZooKeeper会话过期");
                        }
                    }
                });
        //等待zk正常连接后，再往下执行
        connectLatch.await();
        Stat exists = zooKeeper.exists("/locks", false);
        if (exists == null) {
            //创建根节点 -- 持久结点
            zooKeeper.create("/locks", "locks".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
        }
    }


    /**
     * 解锁
     *
     * @throws InterruptedException
     * @throws KeeperException
     */
    public void zkUnLock() throws InterruptedException, KeeperException {
        try {
            if (zooKeeper != null) {
                System.out.println("释放连接");
                zooKeeper.close();
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取zk连接
     */
    public ZooKeeper getZooKeeper() {
        return this.zooKeeper;
    }
}
