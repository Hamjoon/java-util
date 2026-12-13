package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_SBTest {

    @Test
    public void testGetUniqueId() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the class – obtain references to the private static fields
        // -----------------------------------------------------------------
        Class<?> clazz = UniqueIdGenerator.class;

        Field lockField = clazz.getDeclaredField("lock");
        lockField.setAccessible(true);
        ReentrantLock lock = (ReentrantLock) lockField.get(null);

        Field lastTimeMillisField = clazz.getDeclaredField("lastTimeMillis");
        lastTimeMillisField.setAccessible(true);

        Field countField = clazz.getDeclaredField("count");
        countField.setAccessible(true);

        Field serverIdField = clazz.getDeclaredField("serverId");
        serverIdField.setAccessible(true);

        Field lastGeneratedIdField = clazz.getDeclaredField("lastGeneratedId");
        lastGeneratedIdField.setAccessible(true);

        // --------------------------------------------------------------
        // 2. Normal behaviour – two IDs generated within the same ms
        // --------------------------------------------------------------
        lock.lock();
        try {
            // reset internal state
            lastTimeMillisField.setLong(null, 0L);
            countField.setInt(null, 0);
            serverIdField.setLong(null, 7L);          // arbitrary server id
            lastGeneratedIdField.setLong(null, 0L);
        } finally {
            lock.unlock();
        }

        long firstId = UniqueIdGenerator.getUniqueId();
        long secondId = UniqueIdGenerator.getUniqueId();

        // The second call occurs in the same millisecond, therefore count == 1
        // and the id grows by exactly 100 (the count‑multiplier).
        assertEquals("Second ID should be first ID + 100", firstId + 100L, secondId);

        // --------------------------------------------------------------
        // 3. Fallback path – force newId <= lastGeneratedId
        // --------------------------------------------------------------
        lock.lock();
        try {
            // Choose a future timestamp so that the generator will use it
            long futureMillis = System.currentTimeMillis() + 5_000L;
            lastTimeMillisField.setLong(null, futureMillis);
            countField.setInt(null, 0);
            serverIdField.setLong(null, 13L); // a different server id

            // Compute the ID that would be produced without the fallback
            long expectedBaseId = futureMillis * 100_000L + 0L * 100L + 13L;

            // Force the lastGeneratedId to be larger than the computed base
            long forcedLastGenerated = expectedBaseId + 42L;
            lastGeneratedIdField.setLong(null, forcedLastGenerated);
        } finally {
            lock.unlock();
        }

        long fallbackId = UniqueIdGenerator.getUniqueId();

        // Because the calculated newId (expectedBaseId) is <= lastGeneratedId,
        // the method must return lastGeneratedId + 1.
        long expectedFallback = (long) (lastGeneratedIdField.getLong(null) - 1L) + 1L; // lastGeneratedId before call + 1
        assertEquals("Fallback ID should be lastGeneratedId + 1", expectedFallback, fallbackId);
        assertTrue("Fallback ID must be greater than the forced lastGeneratedId",
                fallbackId > (expectedFallback - 1L));
    }
}
