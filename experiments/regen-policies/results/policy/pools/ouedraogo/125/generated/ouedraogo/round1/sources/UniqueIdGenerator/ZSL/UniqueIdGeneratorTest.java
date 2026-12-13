package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.time.Instant;

import static org.junit.Assert.*;

public class UniqueIdGeneratorTest {

    // Reflection handles for the private static fields
    private Field countField;
    private Field count2Field;
    private Field lastTimeMillisField;
    private Field lastTimeMillis19Field;
    private Field lastGeneratedIdField;
    private Field lastGeneratedId19Field;
    private Field serverIdField;

    @Before
    public void setUp() throws Exception {
        countField = UniqueIdGenerator.class.getDeclaredField("count");
        countField.setAccessible(true);
        count2Field = UniqueIdGenerator.class.getDeclaredField("count2");
        count2Field.setAccessible(true);
        lastTimeMillisField = UniqueIdGenerator.class.getDeclaredField("lastTimeMillis");
        lastTimeMillisField.setAccessible(true);
        lastTimeMillis19Field = UniqueIdGenerator.class.getDeclaredField("lastTimeMillis19");
        lastTimeMillis19Field.setAccessible(true);
        lastGeneratedIdField = UniqueIdGenerator.class.getDeclaredField("lastGeneratedId");
        lastGeneratedIdField.setAccessible(true);
        lastGeneratedId19Field = UniqueIdGenerator.class.getDeclaredField("lastGeneratedId19");
        lastGeneratedId19Field.setAccessible(true);
        serverIdField = UniqueIdGenerator.class.getDeclaredField("serverId");
        serverIdField.setAccessible(true);
        resetStaticState();
    }

    @After
    public void tearDown() throws Exception {
        resetStaticState();
    }

    /** Resets all mutable static fields to their initial values. */
    private void resetStaticState() throws Exception {
        countField.setInt(null, 0);
        count2Field.setInt(null, 0);
        lastTimeMillisField.setLong(null, 0L);
        lastTimeMillis19Field.setLong(null, 0L);
        lastGeneratedIdField.setLong(null, 0L);
        lastGeneratedId19Field.setLong(null, 0L);
    }

    /** Helper to extract the server id used by the generator. */
    private int getServerId() throws Exception {
        return (int) serverIdField.get(null);
    }

    @Test
    public void testGetUniqueId_MonotonicAndFormat() {
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();

        assertTrue("Second ID must be greater than first ID", second > first);

        // Verify server id occupies the last two decimal digits
        int serverId = getServerId();
        assertEquals("Server id must match last two digits", serverId, (int) (second % 100));

        // Verify timestamp extraction via getDate matches the division part
        Date extracted = UniqueIdGenerator.getDate(second);
        long expectedMillis = second / 100_000L;
        assertEquals("Extracted date millis must match ID timestamp part", expectedMillis, extracted.getTime());
    }

    @Test
    public void testGetUniqueId19_MonotonicAndFormat() {
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();

        assertTrue("Second ID19 must be greater than first ID19", second > first);

        // Verify server id occupies the last two decimal digits
        int serverId = getServerId();
        assertEquals("Server id must match last two digits of ID19", serverId, (int) (second % 100));

        // Verify timestamp extraction via getDate19 matches the division part
        Date extracted = UniqueIdGenerator.getDate19(second);
        long expectedMillis = second / 1_000_000L;
        assertEquals("Extracted date19 millis must match ID19 timestamp part", expectedMillis, extracted.getTime());
    }

    @Test
    public void testGetInstantAndInstant19() {
        long id = UniqueIdGenerator.getUniqueId();
        Instant instant = UniqueIdGenerator.getInstant(id);
        assertEquals("Instant epoch millis must equal ID timestamp part", id / 100_000L, instant.toEpochMilli());

        long id19 = UniqueIdGenerator.getUniqueId19();
        Instant instant19 = UniqueIdGenerator.getInstant19(id19);
        assertEquals("Instant19 epoch millis must equal ID19 timestamp part", id19 / 1_000_000L, instant19.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant_NegativeIdThrows() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19_NegativeIdThrows() {
        UniqueIdGenerator.getInstant19(-1L);
    }

    @Test
    public void testClockRegressionHandledGracefully() throws Exception {
        // Simulate a future lastTimeMillis (clock moved backwards)
        long future = System.currentTimeMillis() + 1000L;
        lastTimeMillisField.setLong(null, future);
        countField.setInt(null, 0);
        lastGeneratedIdField.setLong(null, 0L);

        long id = UniqueIdGenerator.getUniqueId();

        long timestampPart = id / 100_000L;
        assertEquals("When clock goes backwards, generator must use lastTimeMillis", future, timestampPart);
    }

    @Test
    public void testSequenceOverflowWaitsForNextMillisecond() throws Exception {
        // Prepare state so that the next call will hit the overflow condition.
        long now = System.currentTimeMillis();
        lastTimeMillisField.setLong(null, now);
        countField.setInt(null, 999); // next increment will become 1000 and trigger wait
        lastGeneratedIdField.setLong(null, 0L);

        long id = UniqueIdGenerator.getUniqueId();

        long timestampPart = id / 100_000L;
        assertTrue("ID timestamp must have advanced after sequence overflow", timestampPart > now);
        // After overflow the sequence should have been reset to 0, so the id's sequence component should be 0
        long sequence = (id / 100L) % 1000L; // because sequence occupies the three digits before serverId
        assertEquals("Sequence must be reset after overflow", 0L, sequence);
    }

    @Test
    public void testSequenceOverflow19WaitsForNextMillisecond() throws Exception {
        long now = System.currentTimeMillis();
        lastTimeMillis19Field.setLong(null, now);
        count2Field.setInt(null, 9_999); // next increment triggers overflow
        lastGeneratedId19Field.setLong(null, 0L);

        long id19 = UniqueIdGenerator.getUniqueId19();

        long timestampPart = id19 / 1_000_000L;
        assertTrue("ID19 timestamp must have advanced after sequence overflow", timestampPart > now);
        long sequence = (id19 / 100L) % 10_000L;
        assertEquals("Sequence19 must be reset after overflow", 0L, sequence);
    }

    @Test
    public void testMonotonicIncreasingAcrossMultipleCalls() {
        long previous = UniqueIdGenerator.getUniqueId();
        for (int i = 0; i < 5000; i++) {
            long current = UniqueIdGenerator.getUniqueId();
            assertTrue("IDs must be strictly increasing", current > previous);
            previous = current;
        }
    }

    @Test
    public void testMonotonicIncreasingAcrossMultipleCalls19() {
        long previous = UniqueIdGenerator.getUniqueId19();
        for (int i = 0; i < 20_000; i++) {
            long current = UniqueIdGenerator.getUniqueId19();
            assertTrue("IDs19 must be strictly increasing", current > previous);
            previous = current;
        }
    }
}
