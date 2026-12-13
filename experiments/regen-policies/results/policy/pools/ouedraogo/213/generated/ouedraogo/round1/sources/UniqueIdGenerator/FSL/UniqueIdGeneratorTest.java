package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;
import java.time.*;
import java.lang.reflect.*;

public class UniqueIdGeneratorTest {

    /** Helper to read the private static field {@code serverId}. */
    private static int getServerIdViaReflection() throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField("serverId");
        f.setAccessible(true);
        return (int) f.get(null);
    }

    /** Helper to set a private static long field. */
    private static void setStaticLong(String name, long value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.setLong(null, value);
    }

    /** Helper to set a private static int field. */
    private static void setStaticInt(String name, int value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.setInt(null, value);
    }

    /** Helper to read a private static long field. */
    private static long getStaticLong(String name) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getLong(null);
    }

    /** Helper to read a private static int field. */
    private static int getStaticInt(String name) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.getInt(null);
    }

    @Test
    public void serverIdIsInExpectedRange() throws Exception {
        int serverId = getServerIdViaReflection();
        assertThat("serverId should be between 0 and 99 inclusive", serverId, allOf(greaterThanOrEqualTo(0), lessThanOrEqualTo(99)));
    }

    @Test
    public void getUniqueIdIsMonotonicallyIncreasing() {
        long id1 = UniqueIdGenerator.getUniqueId();
        long id2 = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than first ID", id2 > id1);
    }

    @Test
    public void getUniqueId19IsMonotonicallyIncreasing() {
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second 19‑digit ID should be greater than first", id2 > id1);
    }

    @Test
    public void getDateAndInstantCorrespondToTimestampPortion() {
        long uid = UniqueIdGenerator.getUniqueId();
        Date date = UniqueIdGenerator.getDate(uid);
        Instant instant = UniqueIdGenerator.getInstant(uid);

        long expectedMillis = uid / 100_000L;
        assertEquals("Date should represent uid / 100_000 milliseconds", expectedMillis, date.getTime());
        assertEquals("Instant should represent uid / 100_000 milliseconds", expectedMillis, instant.toEpochMilli());
    }

    @Test
    public void getDate19AndInstant19CorrespondToTimestampPortion() {
        long uid19 = UniqueIdGenerator.getUniqueId19();
        Date date = UniqueIdGenerator.getDate19(uid19);
        Instant instant = UniqueIdGenerator.getInstant19(uid19);

        long expectedMillis = uid19 / 1_000_000L;
        assertEquals("Date19 should represent uid19 / 1_000_000 milliseconds", expectedMillis, date.getTime());
        assertEquals("Instant19 should represent uid19 / 1_000_000 milliseconds", expectedMillis, instant.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void getInstantRejectsNegativeId() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getInstant19RejectsNegativeId() {
        UniqueIdGenerator.getInstant19(-1L);
    }

    @Test
    public void clockRegressionIsHandledGracefully() throws Exception {
        // Simulate a previous timestamp in the future
        long future = System.currentTimeMillis() + 10_000;
        setStaticLong("lastTimeMillis", future);
        setStaticLong("lastGeneratedId", future * 100_000L); // make lastGeneratedId large

        long uid = UniqueIdGenerator.getUniqueId();
        long timestampPart = uid / 100_000L;
        assertEquals("When clock goes backwards, timestamp part should equal lastTimeMillis", future, timestampPart);
    }

    @Test
    public void clockRegressionIsHandledGracefullyFor19() throws Exception {
        long future = System.currentTimeMillis() + 10_000;
        setStaticLong("lastTimeMillis19", future);
        setStaticLong("lastGeneratedId19", future * 1_000_000L);

        long uid19 = UniqueIdGenerator.getUniqueId19();
        long timestampPart = uid19 / 1_000_000L;
        assertEquals("When clock goes backwards for 19‑digit IDs, timestamp part should equal lastTimeMillis19", future, timestampPart);
    }

    @Test
    public void sequenceOverflowForGetUniqueIdWaitsForNextMillisecond() throws Exception {
        long now = System.currentTimeMillis();
        // Force the generator into the state where count == 999 and lastTimeMillis == now
        setStaticLong("lastTimeMillis", now);
        setStaticInt("count", 999);
        setStaticLong("lastGeneratedId", now * 100_000L + 999 * 100L + getServerIdViaReflection());

        long uid = UniqueIdGenerator.getUniqueId();

        // After overflow, the timestamp part must be greater than the previous millisecond
        long timestampPart = uid / 100_000L;
        assertTrue("Timestamp should have advanced after sequence overflow", timestampPart > now);
        // Sequence should have been reset to 0
        long sequence = (uid / 100L) % 1000;
        assertEquals("Sequence after overflow should be 0", 0, sequence);
    }

    @Test
    public void sequenceOverflowForGetUniqueId19WaitsForNextMillisecond() throws Exception {
        long now = System.currentTimeMillis();
        // Force the generator into the state where count2 == 9999 and lastTimeMillis19 == now
        setStaticLong("lastTimeMillis19", now);
        setStaticInt("count2", 9_999);
        setStaticLong("lastGeneratedId19", now * 1_000_000L + 9_999 * 100L + getServerIdViaReflection());

        long uid19 = UniqueIdGenerator.getUniqueId19();

        long timestampPart = uid19 / 1_000_000L;
        assertTrue("Timestamp should have advanced after sequence overflow (19‑digit)", timestampPart > now);
        long sequence = (uid19 / 100L) % 10_000;
        assertEquals("Sequence after overflow should be 0 (19‑digit)", 0, sequence);
    }

    @Test
    public void generatedIdsAreUniqueEvenWhenCalledFromMultipleThreads() throws Exception {
        final Set<Long> ids = Collections.synchronizedSet(new HashSet<>());
        final Set<Long> ids19 = Collections.synchronizedSet(new HashSet<>());

        int threadCount = 20;
        int perThread = 200;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < perThread; j++) {
                    ids.add(UniqueIdGenerator.getUniqueId());
                    ids19.add(UniqueIdGenerator.getUniqueId19());
                }
            });
            threads[i].start();
        }
        for (Thread t : threads) {
            t.join();
        }

        assertEquals("All generated 64‑bit IDs should be unique", threadCount * perThread, ids.size());
        assertEquals("All generated 19‑digit IDs should be unique", threadCount * perThread, ids19.size());

        // Verify global monotonicity across the collected IDs
        List<Long> sorted = new ArrayList<>(ids);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue("IDs must be strictly increasing", sorted.get(i) > sorted.get(i - 1));
        }
    }
}
