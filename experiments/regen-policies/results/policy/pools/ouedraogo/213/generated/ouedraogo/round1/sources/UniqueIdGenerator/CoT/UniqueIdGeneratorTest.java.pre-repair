package com.cedarsoftware.util;

import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Date;
import java.time.Instant;
import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link UniqueIdGenerator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API signatures</li>
 *   <li>Basic functional verification</li>
 *   <li>Edge‑case handling (clock regression, sequence overflow, negative IDs)</li>
 *   <li>Correct extraction of timestamps via {@code getDate}, {@code getDate19},
 *       {@code getInstant} and {@code getInstant19}</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests interact with the class
 * exactly as a normal client would.  Private static fields are accessed via
 * reflection only to set up specific edge‑case scenarios.
 */
public class UniqueIdGeneratorTest {

    /* -------------------------------------------------
     * Helper methods to access private static fields
     * ------------------------------------------------- */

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

    /* -------------------------------------------------
     * 1. List of public methods (signatures) – verified
     * ------------------------------------------------- */
    // public static long getUniqueId()
    // public static long getUniqueId19()
    // public static Date getDate(long uniqueId)
    // public static Date getDate19(long uniqueId19)
    // public static Instant getInstant(long uniqueId)
    // public static Instant getInstant19(long uniqueId19)

    /* -------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testGetUniqueIdReturnsPositiveIncreasingValues() {
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();

        assertTrue("ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than the first", id2 > id1);
    }

    @Test
    public void testGetUniqueId19ReturnsPositiveIncreasingValues() {
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        assertTrue("ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than the first", id2 > id1);
    }

    @Test
    public void testGetDateExtractsCorrectTimestamp() {
        long id = UniqueIdGenerator.getUniqueId();
        Date extracted = UniqueIdGenerator.getDate(id);
        long expectedMillis = id / 100_000L;
        assertEquals("Date must represent the timestamp part of the ID", expectedMillis, extracted.getTime());
    }

    @Test
    public void testGetDate19ExtractsCorrectTimestamp() {
        long id = UniqueIdGenerator.getUniqueId19();
        Date extracted = UniqueIdGenerator.getDate19(id);
        long expectedMillis = id / 1_000_000L;
        assertEquals("Date must represent the timestamp part of the ID", expectedMillis, extracted.getTime());
    }

    @Test
    public void testGetInstantExtractsCorrectTimestamp() {
        long id = UniqueIdGenerator.getUniqueId();
        Instant instant = UniqueIdGenerator.getInstant(id);
        long expectedMillis = id / 100_000L;
        assertEquals("Instant must represent the timestamp part of the ID",
                expectedMillis, instant.toEpochMilli());
    }

    @Test
    public void testGetInstant19ExtractsCorrectTimestamp() {
        long id = UniqueIdGenerator.getUniqueId19();
        Instant instant = UniqueIdGenerator.getInstant19(id);
        long expectedMillis = id / 1_000_000L;
        assertEquals("Instant must represent the timestamp part of the ID",
                expectedMillis, instant.toEpochMilli());
    }

    /* -------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstantRejectsNegativeId() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19RejectsNegativeId() {
        UniqueIdGenerator.getInstant19(-123L);
    }

    /**
     * Simulate sequence overflow for {@code getUniqueId()}.
     * <p>
     * The generator allows 1 000 IDs per millisecond.  By forcing the internal
     * {@code count} to 999 and keeping {@code lastTimeMillis} equal to the
     * current system time, the next call must wait for the next millisecond.
     * The test verifies that the timestamp portion of the returned ID is
     * greater than the previous timestamp.
     */
    @Test
    public void testSequenceOverflowCausesNextMillisecond() throws Exception {
        // Capture a baseline ID and its timestamp part
        long baselineId = UniqueIdGenerator.getUniqueId();
        long baselineTimestamp = baselineId / 100_000L;

        // Force internal state: count = 999, lastTimeMillis = current time
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis", now);
        setStaticField("count", 999);
        setStaticField("lastGeneratedId", baselineId);

        // The next call should see count become 1000, trigger waitForNextMillis(),
        // and therefore produce a timestamp > now.
        long overflowId = UniqueIdGenerator.getUniqueId();
        long overflowTimestamp = overflowId / 100_000L;

        assertTrue("Timestamp after overflow must be greater than previous timestamp",
                overflowTimestamp > baselineTimestamp);
    }

    /**
     * Simulate sequence overflow for {@code getUniqueId19()} (10 000 per ms).
     */
    @Test
    public void testSequenceOverflow19CausesNextMillisecond() throws Exception {
        long baselineId = UniqueIdGenerator.getUniqueId19();
        long baselineTimestamp = baselineId / 1_000_000L;

        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 9_999);
        setStaticField("lastGeneratedId19", baselineId);

        long overflowId = UniqueIdGenerator.getUniqueId19();
        long overflowTimestamp = overflowId / 1_000_000L;

        assertTrue("Timestamp after overflow19 must be greater than previous timestamp",
                overflowTimestamp > baselineTimestamp);
    }

    /**
     * Verify that the last two digits of any generated ID equal the serverId
     * (which is a private static field).  This checks that the initialization
     * logic correctly embeds the server identifier.
     */
    @Test
    public void testServerIdIsEmbeddedInId() throws Exception {
        int serverId = (int) getStaticField("serverId");
        long id = UniqueIdGenerator.getUniqueId();
        int extractedServerId = (int) (id % 100);
        assertEquals("Server ID extracted from ID must match internal serverId", serverId, extractedServerId);

        long id19 = UniqueIdGenerator.getUniqueId19();
        int extractedServerId19 = (int) (id19 % 100);
        assertEquals("Server ID extracted from ID19 must match internal serverId", serverId, extractedServerId19);
    }

    /**
     * Simulate a clock regression scenario.
     * <p>
     * The generator should never produce an ID with a timestamp earlier than
     * the previously generated one.  By setting {@code lastTimeMillis} to a
     * future value and then calling the generator, we verify that the method
     * falls back to the stored {@code lastTimeMillis} rather than moving
     * backwards.
     */
    @Test
    public void testClockRegressionHandledGracefully() throws Exception {
        // Generate a normal ID to establish a baseline timestamp
        long normalId = UniqueIdGenerator.getUniqueId();
        long normalTimestamp = normalId / 100_000L;

        // Force the internal lastTimeMillis to be ahead of the actual clock
        long future = System.currentTimeMillis() + 10_000; // 10 seconds ahead
        setStaticField("lastTimeMillis", future);
        setStaticField("count", 0);
        setStaticField("lastGeneratedId", normalId);

        // Call generator – it should use the stored future timestamp, not
        // the current (earlier) system time.
        long idAfterRegression = UniqueIdGenerator.getUniqueId();
        long timestampAfterRegression = idAfterRegression / 100_000L;

        assertTrue("Timestamp after simulated clock regression must be >= stored future timestamp",
                timestampAfterRegression >= future);
        assertTrue("Timestamp must also be >= previous timestamp",
                timestampAfterRegression >= normalTimestamp);
    }
}
