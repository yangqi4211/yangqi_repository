package org.yq.lock.factory;

import org.apache.zookeeper.CreateMode;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.ZooDefs;
import org.apache.zookeeper.ZooKeeper;
import org.apache.zookeeper.data.Stat;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

/**
 * @author :杨琦
 * @date : 2025/10/9 23:12
 */
public class DistributeZookeeperLock implements Lock {
    private ZooKeeper zooKeeper;
    private String lockName;

    private static final String LOCK_PATH = "/lock";

    public DistributeZookeeperLock(ZooKeeper zooKeeper, String lockName) throws KeeperException, InterruptedException {
        this.zooKeeper = zooKeeper;
        this.lockName = lockName;
        try {
            Stat exists = zooKeeper.exists("/locks", false);
            if (exists == null) {
                //创建根节点 -- 持久结点
                zooKeeper.create("/locks", "locks".getBytes(), ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.PERSISTENT);
            }
        } catch (KeeperException e) {
            e.printStackTrace();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void lock() {
        // 加锁
        this.tryLock();
    }

    @Override
    public void lockInterruptibly() throws InterruptedException {

    }

    /**
     * 尝试加锁
     *
     * @return
     */
    @Override
    public boolean tryLock() {
        try {
            zooKeeper.create(LOCK_PATH + "/" + lockName,
                    null, ZooDefs.Ids.OPEN_ACL_UNSAFE, CreateMode.EPHEMERAL);
            return true;
        } catch (KeeperException | InterruptedException e) {
            try {
                Thread.sleep(200);
                System.out.println("尝试加锁失败！");
               //  this.lock();
            } catch (InterruptedException e1) {
                e1.printStackTrace();
            }
        }
        return false;
    }

    @Override
    public boolean tryLock(long time, TimeUnit unit) throws InterruptedException {
        return false;
    }

    @Override
    public void unlock() {
        try {
            this.zooKeeper.delete(LOCK_PATH + "/" + lockName, 0);
        } catch (InterruptedException e) {
            e.printStackTrace();
        } catch (KeeperException e) {
            e.printStackTrace();
        }
    }

    @Override
    public Condition newCondition() {
        return null;
    }
}
