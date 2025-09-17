package com.example.mytest.isolationLevel.service;

import com.example.mytest.isolationLevel.configuration.ConfigurationTest;
import com.example.mytest.isolationLevel.domain.StatusDomain;
import com.example.mytest.isolationLevel.repository.StatusRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static com.example.mytest.isolationLevel.utils.ThreadUtils.sleep;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;

//@Import(ConfigurationTest.class)
@ActiveProfiles(profiles = {"local"})
@SpringBootTest(properties = "spring.main.allow-bean-definition-overriding=true")
class StatusServiceTest {

    @Autowired
    public ApplicationContext applicationContext;

    @Autowired
    public StatusService service;

    @MockitoSpyBean
    public StatusRepository repository;

    private final Integer BEFORE_EACH_UPDATE = 1;

    private final StatusDomain status1 = new StatusDomain(1L, "DBFB79A1-5E78-4EA8-9FD1-2B2F4217DACC", 1);
    private final StatusDomain status2 = new StatusDomain(1L, "DBFB79A1-5E78-4EA8-9FD1-2B2F4217DACC", 2);
    private final StatusDomain status3 = new StatusDomain(1L, "DBFB79A1-5E78-4EA8-9FD1-2B2F4217DACC", 3);
    private final StatusDomain status4 = new StatusDomain(55L, "XXXXXXXX-XXXX-XXXX-XXXX-XXXXXXXXXXXX", 4);
    private final StatusDomain status5 = new StatusDomain(55L, "AAAAAAAA-AAAA-AAAA-AAAA-AAAAAAAAAAAA", 5);
    private final StatusDomain status6 = new StatusDomain(55L, "BBBBBBBB-BBBB-BBBB-BBBB-BBBBBBBBBBBB", 6);

    @BeforeEach
    void setUp() {
//        repository.update(status1);
        repository.deleteByUuid(status4.getUuid());
    }

//    @Test
//    void testUpdate() {
//        assertDoesNotThrow(() -> {
//            Thread t1 = new Thread(() ->                      service.update(status2), "STATUS2");
//            Thread t2 = new Thread(() -> { sleep(1000); service.update(status3);}, "STATUS3");
//
//            t1.start();
//            t2.start();
//            t1.join();
//            t2.join();
//        });
//
//        Mockito.verify(repository, times(2)).findByUuid(anyString());
//        Mockito.verify(repository, times(2 + BEFORE_EACH_UPDATE)).update(any());
//    }
//
//    @Test
//    void testUpdateThrowException() {
//        assertDoesNotThrow(() -> {
//            Thread t1 = new Thread(() -> service.updateThrowException(status2), "STATUS2");
//            t1.start();
//            t1.join();
//        });
//
//        Mockito.verify(repository, times(1)).findByUuid(anyString());
//        Mockito.verify(repository, times(1 + BEFORE_EACH_UPDATE)).update(any());
//        Assertions.assertEquals(1, repository.findByUuid(status1.getUuid()).getStatus());
//    }

//    @Test
//    void testUpdateWithUpdateLock() {
//        assertDoesNotThrow(() -> {
//            Thread t1 = new Thread(() ->                      service.updateWithUpdateLock(status2), "STATUS2");
//            Thread t2 = new Thread(() -> {sleep(1000);  service.updateWithUpdateLock(status3);}, "STATUS3");
//
//            t1.start();
//            t2.start();
//            t1.join();
//            t2.join();
//        });
//
//        Mockito.verify(repository, times(2)).findByUuidWithUpdateLock(anyString());
//        Mockito.verify(repository, times(2 + BEFORE_EACH_UPDATE)).update(any());
//    }

    @Test
    void testSave() {
        assertDoesNotThrow(() -> {
            Thread t1 = new Thread(() ->                      service.save(status4), "THREAD1");
            Thread t2 = new Thread(() -> { sleep(1000); service.save(status4);}, "THREAD2");

            t1.start();
            t2.start();
            t1.join();
            t2.join();
        });

        Mockito.verify(repository, times(2)).findByUuidWithHoldLock(anyString());
        Mockito.verify(repository, times(1)).save(any());

        assertEquals(1, repository.findAllByUuid(status4.getUuid()).size());
    }

//    @Test
//    void testGet() {
//        assertDoesNotThrow(() -> {
//            Thread t1 = new Thread(() -> service.getUUID(status4), "THREAD1");
//            t1.start();
//            t1.join();
//        });
//
//        Mockito.verify(repository, times(1)).findByUuidWithHoldLock(anyString());
//    }

//    @Test
//    void testGetStatistics() {
//        assertDoesNotThrow(() -> {
//            Thread t1 = new Thread(() -> service.findStatistics(status4), "THREAD1");
//            t1.start();
//            t1.join();
//        });
//
//        Mockito.verify(repository, times(1)).findStatistics(anyString());
//    }

}