package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_SBTest {

    /**
     * Makes a static final field mutable via reflection.
     *
     * @param field the field to modify
     */
    private static void makeWritable(Field field) throws Exception {
        field.setAccessible(true);
        // Remove the final modifier
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);
    }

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
        makeWritable(serverIdField); // serverId is declared final – make it mutable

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
        long forcedLastGenerated;
        try {
            // Choose a future timestamp so that the generator will use it
            long futureMillis = System.currentTimeMillis() + 5_000L;
            lastTimeMillisField.setLong(null, futureMillis);
            countField.setInt(null, 0);
            serverIdField.setLong(null, 13L); // a different server id

            // Compute the ID that would be produced without the fallback
            long expectedBaseId = futureMillis * 100_000L + 0L * 100L + 13L;

            // Force the lastGeneratedId to be larger than the computed base
            forcedLastGenerated = expectedBaseId + 42L;
            lastGeneratedIdField.setLong(null, forcedLastGenerated);
        } finally {
            lock.unlock();
        }

        long fallbackId = UniqueIdGenerator.getUniqueId();

        // Because the calculated newId (expectedBaseId) is <= lastGeneratedId,
        // the method must return lastGeneratedId + 1.
        long expectedFallback = forcedLastGenerated + 1L;
        assertEquals("Fallback ID should be lastGeneratedId + 1", expectedFallback, fallbackId);
        assertTrue("Fallback ID must be greater than the forced lastGeneratedId",
                fallbackId > forcedLastGenerated);
    }
}
