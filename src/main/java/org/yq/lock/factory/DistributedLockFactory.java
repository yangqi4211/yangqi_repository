package org.yq.lock.factory;

import lombok.extern.slf4j.Slf4j;
import org.apache.zookeeper.*;
import org.apache.zookeeper.data.Stat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.locks.Lock;
@Slf4j
@Component
public class DistributedLockFactory {
    @Autowired
    private StringRedisTemplate redisTemplate;
    @Autowired
    private ZkClient zkClient;

    private String lockName;
    private String uuidValue;

    public static final String REDIS_LOCK = "redis";
    public static final String ZOOKEEPER_LOCK = "zookeeper";
    public static final String MYSQL_LOCK = "mysql";

    public DistributedLockFactory() {
        this.uuidValue = UUID.randomUUID().toString();
    }

    public Lock getDistributedLock(String lockType) throws KeeperException, InterruptedException, IOException {
        if (lockType == null) return null;
        if (lockType.equalsIgnoreCase(REDIS_LOCK)) {
            lockName = "redisLock";
            return new DistributeRedisLock(redisTemplate, lockName, uuidValue);
        }else if (lockType.equalsIgnoreCase(ZOOKEEPER_LOCK)) {
            //TODO zookeeper版本的分布式锁实现
            lockName = "zookeeperLock";
            ZooKeeper zooKeeper = zkClient.getZooKeeper();

            // 检查连接状态
            if (zooKeeper.getState() != ZooKeeper.States.CONNECTED) {
                // 检查连接状态
                if (zooKeeper.getState() != ZooKeeper.States.CONNECTED &&
                        zooKeeper.getState() != ZooKeeper.States.CONNECTEDREADONLY) {
                    throw new IllegalStateException("ZooKeeper连接不可用，当前状态: " + zooKeeper.getState());
                }
            }
;            return new DistributeZookeeperLock(zooKeeper, lockName);
        }else if (lockType.equalsIgnoreCase(MYSQL_LOCK)) {
            //TODO mysql版本的分布式锁实现
        }
        return null;
    }
}

