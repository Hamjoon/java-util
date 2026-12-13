package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class UniqueIdGeneratorTest {

    /* ----------------------------------------------------------------------
     * Helper methods to access and reset private static fields via reflection
     * ---------------------------------------------------------------------- */
    private static void setStaticField(String name, Object value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(null, value);
    }

    private static Object getStaticField(String name) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    @After
    public void resetStaticState() throws Exception {
        // Reset all mutable static fields to their initial values
        setStaticField("count", 0);
        setStaticField("count2", 0);
        setStaticField("lastTimeMillis", 0L);
        setStaticField("lastTimeMillis19", 0L);
        setStaticField("lastGeneratedId", 0L);
        setStaticField("lastGeneratedId19", 0L);
    }

    /* ----------------------------------------------------------------------
     * 1. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetUniqueIdBasic() throws Exception {
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();

        assertTrue("ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than first (monotonic)", id2 > id1);

        int serverId = (int) getStaticField("serverId");
        assertEquals("Server ID must be encoded in the last two digits", serverId, (int) (id1 % 100));
        assertEquals("Server ID must be encoded consistently", serverId, (int) (id2 % 100));
    }

    @Test
    public void testGetUniqueId19Basic() throws Exception {
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        assertTrue("ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than first (monotonic)", id2 > id1);

        int serverId = (int) getStaticField("serverId");
        assertEquals("Server ID must be encoded in the last two digits", serverId, (int) (id1 % 100));
        assertEquals("Server ID must be encoded consistently", serverId, (int) (id2 % 100));
    }

    /* ----------------------------------------------------------------------
     * 2. Date extraction tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetDateMatchesTimestamp() {
        long id = UniqueIdGenerator.getUniqueId();
        Date date = UniqueIdGenerator.getDate(id);
        long expectedMillis = id / 100_000L;
        assertEquals("Date should represent the timestamp part of the ID", expectedMillis, date.getTime());
    }

    @Test
    public void testGetDate19MatchesTimestamp() {
        long id = UniqueIdGenerator.getUniqueId19();
        Date date = UniqueIdGenerator.getDate19(id);
        long expectedMillis = id / 1_000_000L;
        assertEquals("Date19 should represent the timestamp part of the ID", expectedMillis, date.getTime());
    }

    /* ----------------------------------------------------------------------
     * 3. Instant extraction tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetInstantPositive() {
        long id = UniqueIdGenerator.getUniqueId();
        Instant instant = UniqueIdGenerator.getInstant(id);
        long expectedMillis = id / 100_000L;
        assertEquals("Instant should represent the timestamp part of the ID", expectedMillis, instant.toEpochMilli());
    }

    @Test
    public void testGetInstant19Positive() {
        long id = UniqueIdGenerator.getUniqueId19();
        Instant instant = UniqueIdGenerator.getInstant19(id);
        long expectedMillis = id / 1_000_000L;
        assertEquals("Instant19 should represent the timestamp part of the ID", expectedMillis, instant.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstantNegativeThrows() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19NegativeThrows() {
        UniqueIdGenerator.getInstant19(-1L);
    }

    /* ----------------------------------------------------------------------
     * 4. Edge‑case: system clock regression handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testClockRegressionHandled() throws Exception {
        // Simulate a future lastTimeMillis (clock moved backwards)
        long future = System.currentTimeMillis() + 5_000L; // 5 seconds ahead
        setStaticField("lastTimeMillis", future);
        setStaticField("lastGeneratedId", 0L); // reset to avoid monotonic bump

        long id = UniqueIdGenerator.getUniqueId();
        long timestampPart = id / 100_000L;
        assertEquals("When clock regresses, generator must use previous (future) timestamp",
                future, timestampPart);
    }

    @Test
    public void testClockRegressionHandled19() throws Exception {
        long future = System.currentTimeMillis() + 5_000L;
        setStaticField("lastTimeMillis19", future);
        setStaticField("lastGeneratedId19", 0L);

        long id = UniqueIdGenerator.getUniqueId19();
        long timestampPart = id / 1_000_000L;
        assertEquals("When clock regresses (19‑digit), generator must use previous (future) timestamp",
                future, timestampPart);
    }

    /* ----------------------------------------------------------------------
     * 5. Edge‑case: monotonic increase when calculated ID would not be greater
     * ---------------------------------------------------------------------- */

    @Test
    public void testMonotonicWhenNewIdNotGreater() throws Exception {
        // Force lastGeneratedId to a high value
        long highLastId = Long.MAX_VALUE - 10;
        setStaticField("lastGeneratedId", highLastId);
        // Ensure the timestamp part is the same as current time so the raw newId would be lower
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis", now);
        setStaticField("count", 0);

        long id = UniqueIdGenerator.getUniqueId();
        assertTrue("Generated ID must be greater than previous even if raw calculation is lower",
                id > highLastId);
        assertEquals("ID should be exactly lastGeneratedId+1", highLastId + 1, id);
    }

    @Test
    public void testMonotonicWhenNewId19NotGreater() throws Exception {
        long highLastId = Long.MAX_VALUE - 10;
        setStaticField("lastGeneratedId19", highLastId);
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 0);

        long id = UniqueIdGenerator.getUniqueId19();
        assertTrue("Generated ID19 must be greater than previous even if raw calculation is lower",
                id > highLastId);
        assertEquals("ID19 should be exactly lastGeneratedId19+1", highLastId + 1, id);
    }

    /* ----------------------------------------------------------------------
     * 6. Edge‑case: sequence overflow forces wait for next millisecond
     * ---------------------------------------------------------------------- */

    @Test
    public void testSequenceOverflowWaitsForNextMillis() throws Exception {
        // Set up the state so the next call will have count == 999 and same millisecond
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis", now);
        setStaticField("count", 999);
        setStaticField("lastGeneratedId", 0L);

        long id = UniqueIdGenerator.getUniqueId();

        long timestampPart = id / 100_000L;
        // Because we overflowed, the generator must have moved to the next millisecond
        assertTrue("Timestamp part must be greater than the original millisecond after overflow",
                timestampPart > now);
        // Count should have been reset to 0 internally; we verify by generating another ID
        long nextId = UniqueIdGenerator.getUniqueId();
        long nextTimestamp = nextId / 100_000L;
        assertEquals("Subsequent ID should stay in the same millisecond as the overflowed one",
                timestampPart, nextTimestamp);
    }

    @Test
    public void testSequenceOverflowWaitsForNextMillis19() throws Exception {
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 9_999);
        setStaticField("lastGeneratedId19", 0L);

        long id = UniqueIdGenerator.getUniqueId19();

        long timestampPart = id / 1_000_000L;
        assertTrue("Timestamp part must be greater than the original millisecond after overflow (19)",
                timestampPart > now);
        long nextId = UniqueIdGenerator.getUniqueId19();
        long nextTimestamp = nextId / 1_000_000L;
        assertEquals("Subsequent 19‑digit ID should stay in the same millisecond as the overflowed one",
                timestampPart, nextTimestamp);
    }
}
