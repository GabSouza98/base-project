package com.example.mytest.isolationLevel.service;

import com.example.mytest.isolationLevel.domain.StatusDomain;
import com.example.mytest.isolationLevel.repository.StatusRepository;
import com.example.mytest.isolationLevel.utils.ThreadUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static java.lang.Thread.currentThread;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatusService {

    @Autowired
    private DataSource dataSource;

    private final StatusRepository repository;

    public StatusDomain getRegistry(String uuid) {
        return repository.findByUuid(uuid);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void update(StatusDomain statusDomain) {
        log.info("Thread {} entered update method", currentThread().getName());

        StatusDomain current = repository.findByUuid(statusDomain.getUuid());
        log.info("Thread {} selected current status {}", currentThread().getName(), current.getStatus());

        ThreadUtils.sleep(3000);

        if (statusDomain.getStatus() > current.getStatus()) {
            repository.update(statusDomain);
            log.info("Thread {} updated from current status {} to new status {}",
                    currentThread().getName(), current.getStatus(), statusDomain.getStatus());
        }

        log.info("Thread {} exited update method", currentThread().getName());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateThrowException(StatusDomain statusDomain) {
        log.info("Thread {} entered update method", currentThread().getName());

        StatusDomain current = repository.findByUuid(statusDomain.getUuid());
        log.info("Thread {} selected current status {}", currentThread().getName(), current.getStatus());

        ThreadUtils.sleep(3000);

        if (statusDomain.getStatus() > current.getStatus()) {
            repository.update(statusDomain);
            log.info("Thread {} updated from current status {} to new status {}",
                    currentThread().getName(), current.getStatus(), statusDomain.getStatus());
        }

        throw new RuntimeException("Oops");
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void updateWithUpdateLock(StatusDomain statusDomain) {
        log.info("Thread {} entered update method", currentThread().getName());

        StatusDomain current = repository.findByUuidWithUpdateLock(statusDomain.getUuid());
//        StatusDomain current = repository.findByIdWithRowLock(statusDomain.getId());
        log.info("Thread {} selected current status {}", currentThread().getName(), current.getStatus());

        ThreadUtils.sleep(3000);

        if (statusDomain.getStatus() > current.getStatus()) {
            repository.update(statusDomain);
            log.info("Thread {} updated from current status {} to new status {}",
                    currentThread().getName(), current.getStatus(), statusDomain.getStatus());
        }

        log.info("Thread {} exited update method", currentThread().getName());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void save(StatusDomain statusDomain) {
        log.info("Thread {} entered save method", currentThread().getName());

        StatusDomain current = repository.findByUuidWithHoldLock(statusDomain.getUuid());
        log.info("Thread {} selected registry {}", currentThread().getName(), current);

        ThreadUtils.sleep(3000);

        if (current == null) {
            Long id = repository.save(statusDomain);
            log.info("Thread {} saved statusDomain and generated id {}", currentThread().getName(), id);
        }

        log.info("Thread {} exited save method", currentThread().getName());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public StatusDomain getUUID(String uuid) {
        log.info("Thread {} entered get method", currentThread().getName());

        StatusDomain current = repository.findByUuidWithHoldLock(uuid);

        log.info("Thread {} selected registry {}", currentThread().getName(), current);
        ThreadUtils.sleep(3000);
        log.info("Thread {} exited get method", currentThread().getName());

        return current;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void getUUID(StatusDomain statusDomain) {
        log.info("Thread {} entered get method", currentThread().getName());

        StatusDomain current = repository.findByUuidWithHoldLock(statusDomain.getUuid());

        log.info("Thread {} selected registry {}", currentThread().getName(), current);
//        ThreadUtils.sleep(3000);
        log.info("Thread {} exited get method", currentThread().getName());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void findStatistics(StatusDomain statusDomain) {
        log.info("Thread {} entered get method", currentThread().getName());

        Object xml = repository.findStatistics(statusDomain.getUuid());

        log.info("Thread {} selected registry {}", currentThread().getName(), xml);
//        ThreadUtils.sleep(3000);
        log.info("Thread {} exited get method", currentThread().getName());
    }

    private String isolationToString(int level) {
        switch (level) {
            case Connection.TRANSACTION_NONE: return "NONE";
            case Connection.TRANSACTION_READ_UNCOMMITTED: return "READ_UNCOMMITTED";
            case Connection.TRANSACTION_READ_COMMITTED: return "READ_COMMITTED";
            case Connection.TRANSACTION_REPEATABLE_READ: return "REPEATABLE_READ";
            case Connection.TRANSACTION_SERIALIZABLE: return "SERIALIZABLE";
            default: return "UNKNOWN(" + level + ")";
        }
    }
}
