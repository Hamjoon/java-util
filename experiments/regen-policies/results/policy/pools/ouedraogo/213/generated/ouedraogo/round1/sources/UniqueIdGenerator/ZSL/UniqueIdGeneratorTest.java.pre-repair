package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;

import static org.junit.Assert.*;

public class UniqueIdGeneratorTest {

    // Reflection helpers to manipulate private static fields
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

    @Before
    public void resetState() throws Exception {
        // Reset mutable static fields to a clean state before each test
        setStaticField("count", 0);
        setStaticField("count2", 0);
        setStaticField("lastTimeMillis", 0L);
        setStaticField("lastTimeMillis19", 0L);
        setStaticField("lastGeneratedId", 0L);
        setStaticField("lastGeneratedId19", 0L);
    }

    @Test
    public void testServerIdIsWithinValidRange() throws Exception {
        int serverId = (int) getStaticField("serverId");
        assertTrue("Server ID should be between 0 and 99 inclusive", serverId >= 0 && serverId <= 99);
    }

    @Test
    public void testMonotonicIncreasing_getUniqueId() {
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than first ID", id2 > id1);
    }

    @Test
    public void testMonotonicIncreasing_getUniqueId19() {
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID19 should be greater than first ID19", id2 > id1);
    }

    @Test
    public void testGetDateAndInstantMatchTimestamp() {
        long id = UniqueIdGenerator.getUniqueId();
        long timestamp = id / 100_000L; // timestamp component in ms

        Date date = UniqueIdGenerator.getDate(id);
        assertEquals("Date derived from ID should match timestamp component", timestamp, date.getTime());

        // Instant version
        java.time.Instant instant = UniqueIdGenerator.getInstant(id);
        assertEquals("Instant derived from ID should match timestamp component",
                timestamp, instant.toEpochMilli());
    }

    @Test
    public void testGetDate19AndInstant19MatchTimestamp() {
        long id19 = UniqueIdGenerator.getUniqueId19();
        long timestamp = id19 / 1_000_000L; // timestamp component in ms

        Date date = UniqueIdGenerator.getDate19(id19);
        assertEquals("Date19 derived from ID should match timestamp component", timestamp, date.getTime());

        java.time.Instant instant = UniqueIdGenerator.getInstant19(id19);
        assertEquals("Instant19 derived from ID should match timestamp component",
                timestamp, instant.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstantNegativeThrows() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19NegativeThrows() {
        UniqueIdGenerator.getInstant19(-1L);
    }

    @Test
    public void testClockRegressionHandled_getUniqueId() throws Exception {
        // Simulate a previous generation that set lastTimeMillis far in the future
        long future = System.currentTimeMillis() + 5_000L; // 5 seconds ahead
        setStaticField("lastTimeMillis", future);

        long id = UniqueIdGenerator.getUniqueId();
        long timestamp = id / 100_000L;
        assertEquals("When clock moves backwards, generator should use last known future timestamp",
                future, timestamp);
    }

    @Test
    public void testClockRegressionHandled_getUniqueId19() throws Exception {
        long future = System.currentTimeMillis() + 5_000L;
        setStaticField("lastTimeMillis19", future);

        long id19 = UniqueIdGenerator.getUniqueId19();
        long timestamp = id19 / 1_000_000L;
        assertEquals("Clock regression handling for getUniqueId19", future, timestamp);
    }

    @Test
    public void testSequenceOverflow_getUniqueId() throws Exception {
        // Force count to 999 and keep lastTimeMillis equal to current time
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis", now);
        setStaticField("count", 999);

        // First call should overflow to next millisecond with count reset to 0
        long id = UniqueIdGenerator.getUniqueId();

        long timestamp = id / 100_000L;
        long sequence = (id % 100_000L) / 100L;

        assertEquals("After overflow, sequence should reset to 0", 0L, sequence);
        assertTrue("Timestamp should have advanced to a later millisecond",
                timestamp > now);
    }

    @Test
    public void testSequenceOverflow_getUniqueId19() throws Exception {
        // Force count2 to 9_999 and set lastTimeMillis19 to current time
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 9_999);

        long id19 = UniqueIdGenerator.getUniqueId19();

        long timestamp = id19 / 1_000_000L;
        long sequence = (id19 % 1_000_000L) / 100L;

        assertEquals("After overflow, sequence19 should reset to 0", 0L, sequence);
        assertTrue("Timestamp19 should have advanced after overflow", timestamp > now);
    }

    @Test
    public void testIdStructure_getUniqueId() {
        long id = UniqueIdGenerator.getUniqueId();
        int serverId = (int) (id % 100L);
        long sequence = (id % 100_000L) / 100L;
        long timestamp = id / 100_000L;

        // Verify each component is within expected bounds
        assertTrue("Server ID should be between 0 and 99", serverId >= 0 && serverId <= 99);
        assertTrue("Sequence for getUniqueId should be between 0 and 999", sequence >= 0 && sequence <= 999);
        assertTrue("Timestamp should be a reasonable positive value", timestamp > 0);
    }

    @Test
    public void testIdStructure_getUniqueId19() {
        long id = UniqueIdGenerator.getUniqueId19();
        int serverId = (int) (id % 100L);
        long sequence = (id % 1_000_000L) / 100L;
        long timestamp = id / 1_000_000L;

        assertTrue("Server ID should be between 0 and 99", serverId >= 0 && serverId <= 99);
        assertTrue("Sequence for getUniqueId19 should be between 0 and 9999", sequence >= 0 && sequence <= 9_999);
        assertTrue("Timestamp should be a reasonable positive value", timestamp > 0);
    }
}
