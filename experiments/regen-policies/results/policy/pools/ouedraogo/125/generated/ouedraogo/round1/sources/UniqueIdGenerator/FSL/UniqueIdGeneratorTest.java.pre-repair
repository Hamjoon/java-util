package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.time.Instant;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link UniqueIdGenerator}.
 * The tests exercise all public APIs, verify monotonicity, timestamp extraction,
 * handling of clock regression, sequence overflow and validation of illegal arguments.
 *
 * NOTE: The static initializer of {@code UniqueIdGenerator} determines the
 * {@code serverId} at class‑load time.  The exact value is not asserted; the
 * tests only rely on the fact that it is a two‑digit number (0‑99) and that it
 * participates in the low‑order part of the generated IDs.
 */
public class UniqueIdGeneratorTest {

    /** Helper to obtain the private static {@code serverId} field via reflection. */
    private static int getServerId() throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField("serverId");
        f.setAccessible(true);
        return f.getInt(null);
    }

    /** Helper to obtain and optionally modify a private static long field. */
    private static long getStaticLong(String name) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getLong(null);
    }

    private static void setStaticLong(String name, long value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.setLong(null, value);
    }

    /** Helper to obtain and optionally modify a private static int field. */
    private static int getStaticInt(String name) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(null);
    }

    private static void setStaticInt(String name, int value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.setInt(null, value);
    }

    /** Extracts the timestamp component from a normal (13‑14‑digit) ID. */
    private static long timestampFromId(long id) {
        return id / 100_000L;
    }

    /** Extracts the timestamp component from a 19‑digit ID. */
    private static long timestampFromId19(long id) {
        return id / 1_000_000L;
    }

    @Test
    public void testGetUniqueIdMonotonicity() {
        long previous = UniqueIdGenerator.getUniqueId();
        for (int i = 0; i < 200; i++) {
            long current = UniqueIdGenerator.getUniqueId();
            assertTrue("IDs must be strictly increasing", current > previous);
            previous = current;
        }
    }

    @Test
    public void testGetUniqueId19Monotonicity() {
        long previous = UniqueIdGenerator.getUniqueId19();
        for (int i = 0; i < 500; i++) {
            long current = UniqueIdGenerator.getUniqueId19();
            assertTrue("19‑digit IDs must be strictly increasing", current > previous);
            previous = current;
        }
    }

    @Test
    public void testDateExtractionFromId() {
        long id = UniqueIdGenerator.getUniqueId();
        long ts = timestampFromId(id);
        Date expected = new Date(ts);
        assertEquals("getDate should return the timestamp embedded in the ID", expected, UniqueIdGenerator.getDate(id));
        Instant instant = UniqueIdGenerator.getInstant(id);
        assertEquals("Instant should represent the same millisecond as Date", expected.getTime(), instant.toEpochMilli());
    }

    @Test
    public void testDateExtractionFromId19() {
        long id = UniqueIdGenerator.getUniqueId19();
        long ts = timestampFromId19(id);
        Date expected = new Date(ts);
        assertEquals("getDate19 should return the timestamp embedded in the 19‑digit ID", expected, UniqueIdGenerator.getDate19(id));
        Instant instant = UniqueIdGenerator.getInstant19(id);
        assertEquals("Instant19 should represent the same millisecond as Date", expected.getTime(), instant.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstantRejectsNegativeId() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19RejectsNegativeId() {
        UniqueIdGenerator.getInstant19(-1L);
    }

    /**
     * Simulates a clock regression: the system clock moves backwards.
     * The generator must not produce an ID with a timestamp earlier than the
     * previously recorded {@code lastTimeMillis}.
     */
    @Test
    public void testClockRegressionHandling() throws Exception {
        // Capture a normal ID to get a baseline timestamp.
        long baselineId = UniqueIdGenerator.getUniqueId();
        long baselineTs = timestampFromId(baselineId);

        // Force the internal lastTimeMillis to be far in the future.
        long future = baselineTs + 10_000L; // 10 seconds ahead
        setStaticLong("lastTimeMillis", future);
        setStaticLong("lastGeneratedId", baselineId); // ensure ordering check uses previous value

        // Now invoke getUniqueId – the method should detect the regression and use the stored future timestamp.
        long idAfterRegression = UniqueIdGenerator.getUniqueId();
        long tsAfterRegression = timestampFromId(idAfterRegression);

        assertTrue("Timestamp after regression must be >= forced future timestamp",
                tsAfterRegression >= future);
        assertTrue("ID after regression must be greater than previous ID",
                idAfterRegression > baselineId);
    }

    /**
     * Forces the sequence counter to its maximum (999) for the standard ID generator.
     * The next call must roll over to the next millisecond and reset the sequence to zero.
     */
    @Test
    public void testSequenceOverflowResetsAndAdvancesTimestamp() throws Exception {
        // Ensure we start from a known clean state.
        long now = System.currentTimeMillis();
        setStaticLong("lastTimeMillis", now);
        setStaticInt("count", 999); // next call will increment to 1000 -> overflow path
        setStaticLong("lastGeneratedId", 0L); // reset ordering guard

        // Capture the ID before overflow handling.
        long idBefore = UniqueIdGenerator.getUniqueId();
        long tsBefore = timestampFromId(idBefore);
        int seqBefore = (int) ((idBefore % 100_000L) / 100L); // sequence part

        // The sequence should be 999 (max) for the ID we just obtained.
        assertEquals("Sequence should be at its maximum before overflow", 999, seqBefore);

        // Next call triggers overflow handling.
        long idAfter = UniqueIdGenerator.getUniqueId();
        long tsAfter = timestampFromId(idAfter);
        int seqAfter = (int) ((idAfter % 100_000L) / 100L); // sequence part after overflow

        // Verify that the timestamp advanced.
        assertTrue("Timestamp must advance after sequence overflow", tsAfter > tsBefore);
        // Verify that the sequence reset to zero.
        assertEquals("Sequence must reset to 0 after overflow", 0, seqAfter);
        // Verify low‑order part consists only of the serverId.
        int serverId = getServerId();
        long lowOrder = idAfter % 100_000L;
        assertEquals("Low‑order part after overflow should be only serverId", serverId, lowOrder);
    }

    /**
     * Forces the sequence counter to its maximum (9,999) for the 19‑digit ID generator.
     * The next call must roll over to the next millisecond and reset the sequence to zero.
     */
    @Test
    public void testSequenceOverflow19ResetsAndAdvancesTimestamp() throws Exception {
        long now = System.currentTimeMillis();
        setStaticLong("lastTimeMillis19", now);
        setStaticInt("count2", 9_999); // next call will overflow
        setStaticLong("lastGeneratedId19", 0L);

        long idBefore = UniqueIdGenerator.getUniqueId19();
        long tsBefore = timestampFromId19(idBefore);
        int seqBefore = (int) ((idBefore % 1_000_000L) / 100L); // sequence part (0‑9999)

        assertEquals("Sequence should be at its maximum before overflow (19‑digit)", 9_999, seqBefore);

        long idAfter = UniqueIdGenerator.getUniqueId19();
        long tsAfter = timestampFromId19(idAfter);
        int seqAfter = (int) ((idAfter % 1_000_000L) / 100L);

        assertTrue("Timestamp must advance after 19‑digit sequence overflow", tsAfter > tsBefore);
        assertEquals("Sequence must reset to 0 after overflow (19‑digit)", 0, seqAfter);
        int serverId = getServerId();
        long lowOrder = idAfter % 1_000_000L;
        assertEquals("Low‑order part after overflow (19‑digit) should be only serverId", serverId, lowOrder);
    }
}
