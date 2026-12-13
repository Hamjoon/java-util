package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;

public class UniqueIdGeneratorTest {

    // Reflection helpers ----------------------------------------------------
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

    // Preserve original static state so tests are isolated --------------------
    private long originalLastTimeMillis;
    private long originalLastTimeMillis19;
    private int originalCount;
    private int originalCount2;
    private long originalLastGeneratedId;
    private long originalLastGeneratedId19;

    @Before
    public void captureState() throws Exception {
        originalLastTimeMillis = (long) getStaticField("lastTimeMillis");
        originalLastTimeMillis19 = (long) getStaticField("lastTimeMillis19");
        originalCount = (int) getStaticField("count");
        originalCount2 = (int) getStaticField("count2");
        originalLastGeneratedId = (long) getStaticField("lastGeneratedId");
        originalLastGeneratedId19 = (long) getStaticField("lastGeneratedId19");
    }

    @After
    public void restoreState() throws Exception {
        setStaticField("lastTimeMillis", originalLastTimeMillis);
        setStaticField("lastTimeMillis19", originalLastTimeMillis19);
        setStaticField("count", originalCount);
        setStaticField("count2", originalCount2);
        setStaticField("lastGeneratedId", originalLastGeneratedId);
        setStaticField("lastGeneratedId19", originalLastGeneratedId19);
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetUniqueIdReturnsMonotonicallyIncreasingValues() {
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than first ID", id2 > id1);
    }

    @Test
    public void testGetUniqueId19ReturnsMonotonicallyIncreasingValues() {
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second 19‑digit ID should be greater than first", id2 > id1);
    }

    @Test
    public void testGetDateMatchesTimestampPartOfUniqueId() {
        long id = UniqueIdGenerator.getUniqueId();
        long timestampPart = id / 100_000L;
        Date extracted = UniqueIdGenerator.getDate(id);
        assertEquals("Date extracted from ID should match timestamp part", timestampPart, extracted.getTime());
    }

    @Test
    public void testGetDate19MatchesTimestampPartOfUniqueId19() {
        long id = UniqueIdGenerator.getUniqueId19();
        long timestampPart = id / 1_000_000L;
        Date extracted = UniqueIdGenerator.getDate19(id);
        assertEquals("Date19 extracted from ID should match timestamp part", timestampPart, extracted.getTime());
    }

    @Test
    public void testGetInstantAndGetInstant19PositiveIds() {
        long id = UniqueIdGenerator.getUniqueId();
        Instant instant = UniqueIdGenerator.getInstant(id);
        assertEquals("Instant epoch milli should equal timestamp part", id / 100_000L, instant.toEpochMilli());

        long id19 = UniqueIdGenerator.getUniqueId19();
        Instant instant19 = UniqueIdGenerator.getInstant19(id19);
        assertEquals("Instant19 epoch milli should equal timestamp part", id19 / 1_000_000L, instant19.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstantThrowsOnNegativeId() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19ThrowsOnNegativeId() {
        UniqueIdGenerator.getInstant19(-123L);
    }

    // ----------------------------------------------------------------------
    // Edge‑case tests (clock regression, sequence overflow)
    // ----------------------------------------------------------------------

    @Test
    public void testClockRegressionHandledGracefullyInGetUniqueId() throws Exception {
        // Simulate that the last generated timestamp is in the future
        long future = System.currentTimeMillis() + 5_000L;
        setStaticField("lastTimeMillis", future);
        setStaticField("lastGeneratedId", future * 100_000L); // make lastGeneratedId consistent

        long id = UniqueIdGenerator.getUniqueId();
        long timestampPart = id / 100_000L;

        // Because current time is behind lastTimeMillis, the method should use lastTimeMillis
        assertEquals("Timestamp part should equal stored future time", future, timestampPart);
    }

    @Test
    public void testClockRegressionHandledGracefullyInGetUniqueId19() throws Exception {
        long future = System.currentTimeMillis() + 10_000L;
        setStaticField("lastTimeMillis19", future);
        setStaticField("lastGeneratedId19", future * 1_000_000L);

        long id = UniqueIdGenerator.getUniqueId19();
        long timestampPart = id / 1_000_000L;

        assertEquals("Timestamp part should equal stored future time for 19‑digit ID", future, timestampPart);
    }

    @Test
    public void testSequenceOverflowWaitsForNextMillisecondInGetUniqueId() throws Exception {
        // Force count to be just before overflow and keep lastTimeMillis stable
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis", now);
        setStaticField("count", 999); // next call will exceed 1000

        long id = UniqueIdGenerator.getUniqueId();
        long newTimestamp = id / 100_000L;

        // The timestamp must have advanced to at least now+1
        assertTrue("Timestamp should have advanced after sequence overflow", newTimestamp > now);
        // Count should have been reset to 0, which we infer because the low‑order sequence bits are 0
        long sequence = (id / 100L) % 1000L;
        assertEquals("Sequence should reset to 0 after waiting for next millisecond", 0L, sequence);
    }

    @Test
    public void testSequenceOverflowWaitsForNextMillisecondInGetUniqueId19() throws Exception {
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 9_999); // next call will exceed 10,000

        long id = UniqueIdGenerator.getUniqueId19();
        long newTimestamp = id / 1_000_000L;

        assertTrue("Timestamp should have advanced after 19‑digit sequence overflow", newTimestamp > now);
        long sequence = (id / 100L) % 10_000L;
        assertEquals("Sequence should reset to 0 after waiting for next millisecond (19‑digit)", 0L, sequence);
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks
    // ----------------------------------------------------------------------

    @Test
    public void testServerIdIsWithinTwoDigits() throws Exception {
        // serverId is a private static final int; we can read it via reflection
        int serverId = (int) getStaticField("serverId");
        assertTrue("Server ID should be between 0 and 99 inclusive", serverId >= 0 && serverId <= 99);
    }

    @Test
    public void testGeneratedIdContainsServerId() {
        int serverId = (int) getStaticField("serverId");
        long id = UniqueIdGenerator.getUniqueId();
        long id19 = UniqueIdGenerator.getUniqueId19();

        long lastTwoDigits = id % 100L;
        long lastTwoDigits19 = id19 % 100L;

        assertEquals("Last two digits of ID should equal serverId", serverId, lastTwoDigits);
        assertEquals("Last two digits of 19‑digit ID should equal serverId", serverId, lastTwoDigits19);
    }
}
