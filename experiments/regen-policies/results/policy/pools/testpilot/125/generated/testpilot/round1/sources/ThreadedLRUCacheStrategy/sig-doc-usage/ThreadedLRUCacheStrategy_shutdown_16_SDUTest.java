package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SDUTest {

    @Test
    public void testShutdown() throws Exception {
        // -----------------------------------------------------------------
        // 1. Force the static scheduler to be created (if it is lazily init‑ed)
        // -----------------------------------------------------------------
        try {
            // Most implementations have a no‑arg constructor; if not, this
            // block will simply be ignored – the goal is only to trigger any
            // static initialisation that creates the scheduler.
            new ThreadedLRUCacheStrategy<>();
        } catch (Throwable ignored) {
            // The strategy may be abstract or have no public ctor – that's fine.
        }

        // --------------------------------------------------------------
        // 2. Obtain the private static scheduler field via reflection.
        // --------------------------------------------------------------
        Field schedulerField = ThreadedLRUCacheStrategy.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        Object schedulerObj = schedulerField.get(null);

        // --------------------------------------------------------------
        // 3. If the scheduler exists, verify it is not already shut down.
        // --------------------------------------------------------------
        if (schedulerObj != null) {
            ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerObj;
            assertFalse("Scheduler should be active before shutdown()", scheduler.isShutdown());
        }

        // --------------------------------------------------------------
        // 4. Invoke the shutdown method under test.
        // --------------------------------------------------------------
        ThreadedLRUCacheStrategy.shutdown();

        // --------------------------------------------------------------
        // 5. After shutdown the scheduler must be either null or shut down.
        // --------------------------------------------------------------
        schedulerObj = schedulerField.get(null);
        if (schedulerObj != null) {
            ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerObj;
            assertTrue("Scheduler must be shut down after shutdown()", scheduler.isShutdown());
        } else {
            // Some implementations null‑out the reference after shutdown.
            assertNull("Scheduler reference should be null after shutdown()", schedulerObj);
        }
    }
}
