package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.time.Instant;
import java.util.concurrent.*;
import static org.junit.Assert.*;

public class UniqueIdGeneratorTest {

    /** Helper to reset all mutable static fields before each test so tests are independent. */
    @Before
    public void resetStaticState() throws Exception {
        // Primitive static fields
        setStaticInt("count", 0);
        setStaticInt("count2", 0);
        setStaticLong("lastTimeMillis", 0L);
        setStaticLong("lastTimeMillis19", 0L);
        setStaticLong("lastGeneratedId", 0L);
        setStaticLong("lastGeneratedId19", 0L);
        // The lock objects do not need resetting – they are re‑entrant and stateless.
    }

    private void setStaticInt(String name, int value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.setInt(null, value);
    }

    private void setStaticLong(String name, long value) throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField(name);
        f.setAccessible(true);
        f.setLong(null, value);
    }

    private int getServerId() throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField("serverId");
        f.setAccessible(true);
        return f.getInt(null);
    }

    /** -------------------------------------------------------------------- **/
    /** BASIC FUNCTIONALITY TESTS                                            **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testGetUniqueIdBasic() throws Exception {
        long id = UniqueIdGenerator.getUniqueId();
        assertTrue("ID should be positive", id > 0);

        int serverId = getServerId();
        long expectedServerPart = id % 100;
        assertEquals("Last two digits must be the server id", serverId, expectedServerPart);

        long timestampPart = id / 100_000;
        long now = System.currentTimeMillis();
        // Allow a small drift (a few milliseconds) because the call may span a millisecond boundary.
        assertTrue("Timestamp part should be close to current time",
                Math.abs(now - timestampPart) <= 5);
    }

    @Test
    public void testGetUniqueIdMonotonicIncreasing() {
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID must be greater than first ID", second > first);
    }

    @Test
    public void testGetUniqueId19Basic() throws Exception {
        long id = UniqueIdGenerator.getUniqueId19();
        assertTrue("ID should be positive", id > 0);

        int serverId = getServerId();
        assertEquals("Server id must occupy the last two digits", serverId, id % 100);

        long timestampPart = id / 1_000_000;
        long now = System.currentTimeMillis();
        assertTrue("Timestamp part should be close to current time",
                Math.abs(now - timestampPart) <= 5);
    }

    @Test
    public void testGetUniqueId19MonotonicIncreasing() {
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID must be greater than first ID", second > first);
    }

    /** -------------------------------------------------------------------- **/
    /** EDGE CASES – CLOCK REGRESSION & SEQUENCE OVERFLOW                     **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testClockRegressionHandledGracefully() throws Exception {
        // Simulate a future lastTimeMillis (clock moved forward) then call the method.
        long future = System.currentTimeMillis() + 5000;
        setStaticLong("lastTimeMillis", future);

        long id = UniqueIdGenerator.getUniqueId();
        long timestampPart = id / 100_000;
        assertEquals("When clock goes backwards the generator must reuse lastTimeMillis",
                future, timestampPart);
    }

    @Test
    public void testSequenceOverflowWaitsForNextMillisecond() throws Exception {
        // Force the sequence counter to be just before the overflow limit.
        long now = System.currentTimeMillis();
        setStaticLong("lastTimeMillis", now);
        setStaticInt("count", 999); // next call will increment to 1000 and trigger wait

        long before = now;
        long id = UniqueIdGenerator.getUniqueId();

        long timestampPart = id / 100_000;
        // The timestamp must have advanced because the generator had to wait for the next ms.
        assertTrue("Timestamp must be greater than the previous millisecond after overflow",
                timestampPart > before);
    }

    @Test
    public void testSequenceOverflow19WaitsForNextMillisecond() throws Exception {
        long now = System.currentTimeMillis();
        setStaticLong("lastTimeMillis19", now);
        setStaticInt("count2", 9_999); // next call will overflow

        long id = UniqueIdGenerator.getUniqueId19();
        long timestampPart = id / 1_000_000;
        assertTrue("Timestamp must advance after 10,000 IDs in the same millisecond",
                timestampPart > now);
    }

    /** -------------------------------------------------------------------- **/
    /** DATE / INSTANT EXTRACTION TESTS                                      **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testGetDateExtractsCorrectTimestamp() {
        long id = UniqueIdGenerator.getUniqueId();
        Date date = UniqueIdGenerator.getDate(id);
        long expectedMillis = id / 100_000;
        assertEquals("Date milliseconds must match the timestamp part of the ID",
                expectedMillis, date.getTime());
    }

    @Test
    public void testGetDate19ExtractsCorrectTimestamp() {
        long id = UniqueIdGenerator.getUniqueId19();
        Date date = UniqueIdGenerator.getDate19(id);
        long expectedMillis = id / 1_000_000;
        assertEquals("Date milliseconds must match the timestamp part of the ID19",
                expectedMillis, date.getTime());
    }

    @Test
    public void testGetInstantValidPositive() {
        long id = UniqueIdGenerator.getUniqueId();
        Instant instant = UniqueIdGenerator.getInstant(id);
        assertEquals("Instant epoch milli must match the timestamp part of the ID",
                id / 100_000, instant.toEpochMilli());
    }

    @Test
    public void testGetInstant19ValidPositive() {
        long id = UniqueIdGenerator.getUniqueId19();
        Instant instant = UniqueIdGenerator.getInstant19(id);
        assertEquals("Instant epoch milli must match the timestamp part of the ID19",
                id / 1_000_000, instant.toEpochMilli());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstantRejectsNegative() {
        UniqueIdGenerator.getInstant(-1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetInstant19RejectsNegative() {
        UniqueIdGenerator.getInstant19(-1L);
    }

    /** -------------------------------------------------------------------- **/
    /** SERVER ID VALIDATION                                                **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testServerIdIsWithinExpectedRange() throws Exception {
        int serverId = getServerId();
        assertTrue("Server ID must be between 0 and 99 inclusive", serverId >= 0 && serverId <= 99);
    }

    /** -------------------------------------------------------------------- **/
    /** CONCURRENCY TEST – HIGH THREAD COUNT                                 **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testConcurrentGenerationProducesUniqueMonotonicIds() throws Exception {
        final int threads = 10;
        final int idsPerThread = 200;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        Set<Long> uniqueIds = Collections.newSetFromMap(new ConcurrentHashMap<>());
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            futures.add(exec.submit(() -> {
                for (int i = 0; i < idsPerThread; i++) {
                    long id = UniqueIdGenerator.getUniqueId();
                    assertTrue("Generated ID must be positive", id > 0);
                    // The Set#add method returns false if the element was already present.
                    assertTrue("All generated IDs must be unique", uniqueIds.add(id));
                }
            }));
        }

        // Wait for all tasks to finish; any exception will be re‑thrown.
        for (Future<?> f : futures) {
            f.get(); // will throw ExecutionException on failure
        }
        exec.shutdownNow();

        // Verify total count
        assertEquals("Total number of unique IDs must equal threads * idsPerThread",
                threads * idsPerThread, uniqueIds.size());

        // Verify monotonic increase across the whole set by sorting
        List<Long> sorted = new ArrayList<>(uniqueIds);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue("IDs must be strictly increasing when ordered", sorted.get(i) > sorted.get(i - 1));
        }
    }
}
