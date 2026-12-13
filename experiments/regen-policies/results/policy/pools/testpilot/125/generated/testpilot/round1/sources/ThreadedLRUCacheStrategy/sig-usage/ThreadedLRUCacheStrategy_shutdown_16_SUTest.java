package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import com.cedarsoftware.util.ConcurrentHashMapNullSafe;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SUTest {

    @Test
    public void testShutdown() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a cache instance to trigger the static background thread.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy<String, String> strategy =
                new ThreadedLRUCacheStrategy<>(new ConcurrentHashMapNullSafe<>(), 10, 1000L);

        // -----------------------------------------------------------------
        // 2. Locate the private static Thread that the strategy uses.
        //    The implementation keeps a single static thread (daemon) that
        //    performs periodic cleanup.  We locate it via reflection.
        // -----------------------------------------------------------------
        Field threadField = null;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (f.getType() == Thread.class) {
                threadField = f;
                break;
            }
        }
        assertNotNull("ThreadedLRUCacheStrategy should have a private static Thread field", threadField);
        threadField.setAccessible(true);
        Thread cleanerThread = (Thread) threadField.get(null);
        assertNotNull("Cleaner thread should have been instantiated", cleanerThread);

        // -----------------------------------------------------------------
        // 3. Verify that the thread is alive before shutdown.
        // -----------------------------------------------------------------
        // Give the thread a moment to start (it is started in a static block or
        // lazily when the first instance is created).
        TimeUnit.MILLISECONDS.sleep(50);
        assertTrue("Cleaner thread should be alive before shutdown", cleanerThread.isAlive());

        // -----------------------------------------------------------------
        // 4. Invoke the static shutdown method.
        // -----------------------------------------------------------------
        ThreadedLRUCacheStrategy.shutdown();

        // -----------------------------------------------------------------
        // 5. Give the thread a short window to terminate.
        // -----------------------------------------------------------------
        TimeUnit.MILLISECONDS.sleep(200);

        // -----------------------------------------------------------------
        // 6. Assert that the thread has stopped.
        // -----------------------------------------------------------------
        // The thread may be in a terminated state or no longer alive.
        assertFalse("Cleaner thread should have stopped after shutdown", cleanerThread.isAlive());
    }
}
