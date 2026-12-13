package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Locate the static executor/scheduler field inside ThreadedLRUCacheStrategy.
        Field execField = null;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (ExecutorService.class.isAssignableFrom(f.getType())) {
                execField = f;
                break;
            }
        }
        assertNotNull("ThreadedLRUCacheStrategy does not contain an ExecutorService field", execField);
        execField.setAccessible(true);

        // Obtain the executor instance (it is static, so pass null as the target object).
        ExecutorService executor = (ExecutorService) execField.get(null);
        assertNotNull("ExecutorService instance should not be null before shutdown", executor);

        // If the executor is already shut down (perhaps from a previous test run), the
        // shutdown() method should leave it in the shut‑down state – the assertion below
        // will still hold. Otherwise, invoke shutdown() and verify the state changes.
        ThreadedLRUCacheStrategy.shutdown();

        // After shutdown, the executor must report being shut down.
        assertTrue("ExecutorService should be shut down after calling ThreadedLRUCacheStrategy.shutdown()",
                executor.isShutdown());
    }
}
