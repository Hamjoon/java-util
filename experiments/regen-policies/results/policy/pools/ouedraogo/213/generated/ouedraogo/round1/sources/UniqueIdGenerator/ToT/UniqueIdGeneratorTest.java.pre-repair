package com.cedarsoftware.util;

import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Date;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UniqueIdGeneratorTest {

    // ---------- Reflection helpers ----------
    private static void setStaticField(String name, Object value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        // remove final modifier if present
        java.lang.reflect.Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        f.set(null, value);
    }

    private static Object getStaticField(String name) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    private static int getServerId() throws Exception {
        return (int) getStaticField("serverId");
    }

    // ---------- Reset static state before each test ----------
    @Before
    public void resetState() throws Exception {
        setStaticField("count", 0);
        setStaticField("count2", 0);
        setStaticField("lastTimeMillis", 0L);
        setStaticField("lastTimeMillis19", 0L);
        setStaticField("lastGeneratedId", 0L);
        setStaticField("lastGeneratedId19", 0L);
    }

    // ---------- Tests for getUniqueId ----------
    @Test
    public void testGetUniqueId_basicMonotonicAndStructure() {
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();

        assertThat(id2, greaterThan(id1));
        assertThat(id1, greaterThan(0L));

        int serverId = getServerId();

        // Verify serverId occupies the last two digits
        assertEquals(serverId, (int) (id1 % 100));
        assertEquals(serverId, (int) (id2 % 100));

        // Verify sequence part (hundreds)
        long seq1 = (id1 / 100) % 1000;
        long seq2 = (id2 / 100) % 1000;
        // Since calls are likely within same millisecond, seq2 should be >= seq1
        assertThat(seq2, greaterThanOrEqualTo(seq1));
    }

    @Test
    public void testGetUniqueId_monotonicAcrossMilliseconds() throws InterruptedException {
        long id1 = UniqueIdGenerator.getUniqueId();
        Thread.sleep(2); // ensure next millisecond
        long id2 = UniqueIdGenerator.getUniqueId();

        assertThat(id2, greaterThan(id1));

        // Timestamp component must increase
        long ts1 = id1 / 100_000;
        long ts2 = id2 / 100_000;
        assertThat(ts2, greaterThan(ts1));
    }

    @Test
    public void testGetUniqueId_sequenceOverflowWaitsForNextMillisecond() throws Exception {
        // Force the generator to be at the edge of the sequence limit
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis", now);
        setStaticField("count", 999); // next call will hit 1000 and trigger wait

        long before = System.currentTimeMillis();
        long id = UniqueIdGenerator.getUniqueId();
        long after = System.currentTimeMillis();

        // The call must have waited at least 1 ms
        assertThat(after - before, greaterThanOrEqualTo(1L));

        // Verify that the timestamp part of the ID is greater than the forced 'now'
        long ts = id / 100_000;
        assertThat(ts, greaterThan(now));
    }

    @Test
    public void testGetUniqueId_handlesClockRegressionGracefully() throws Exception {
        long future = System.currentTimeMillis() + 50;
        setStaticField("lastTimeMillis", future);
        // count is zero, lastGeneratedId is zero

        long id = UniqueIdGenerator.getUniqueId();

        // The generator should use the future timestamp (not go backwards)
        long ts = id / 100_000;
        assertEquals(future, ts);
        assertThat(id, greaterThan(0L));
    }

    // ---------- Tests for getUniqueId19 ----------
    @Test
    public void testGetUniqueId19_basicMonotonicAndStructure() {
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        assertThat(id2, greaterThan(id1));
        assertThat(id1, greaterThan(0L));

        int serverId = getServerId();

        // Verify serverId occupies the last two digits
        assertEquals(serverId, (int) (id1 % 100));
        assertEquals(serverId, (int) (id2 % 100));

        // Verify sequence part (hundreds) – 4‑digit sequence, so modulo 10_000 after dividing by 100
        long seq1 = (id1 / 100) % 10_000;
        long seq2 = (id2 / 100) % 10_000;
        assertThat(seq2, greaterThanOrEqualTo(seq1));
    }

    @Test
    public void testGetUniqueId19_sequenceOverflow() throws Exception {
        long now = System.currentTimeMillis();
        setStaticField("lastTimeMillis19", now);
        setStaticField("count2", 9_999); // next call will overflow

        long before = System.currentTimeMillis();
        long id = UniqueIdGenerator.getUniqueId19();
        long after = System.currentTimeMillis();

        // Must have waited for the next millisecond
        assertThat(after - before, greaterThanOrEqualTo(1L));

        long ts = id / 1_000_000;
        assertThat(ts, greaterThan(now));
    }

    // ---------- Tests for date/instant extraction ----------
    @Test
    public void testGetDate_andGetInstant_matchTimestamp() {
        long id = UniqueIdGenerator.getUniqueId();

        Date date = UniqueIdGenerator.getDate(id);
        Instant instant = UniqueIdGenerator.getInstant(id);

        long expectedMillis = id / 100_000;
        assertEquals(expectedMillis, date.getTime());
        assertEquals(Instant.ofEpochMilli(expectedMillis), instant);
    }

    @Test
    public void testGetDate19_andGetInstant19_matchTimestamp() {
        long id = UniqueIdGenerator.getUniqueId19();

        Date date = UniqueIdGenerator.getDate19(id);
        Instant instant = UniqueIdGenerator.getInstant19(id);

        long expectedMillis = id / 1_000_000;
        assertEquals(expectedMillis, date.getTime());
        assertEquals(Instant.ofEpochMilli(expectedMillis), instant);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant_negativeIdThrows() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19_negativeIdThrows() {
        UniqueIdGenerator.getInstant19(-123L);
    }

    // ---------- Test that serverId is within expected bounds ----------
    @Test
    public void testServerId_isInRangeZeroToNinetyNine() throws Exception {
        int serverId = getServerId();
        assertThat(serverId, allOf(greaterThanOrEqualTo(0), lessThan(100)));
    }
}
