package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.BeforeClass;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UniqueIdGeneratorTest {

    /*** -----------------------------------------------------------------------
     *  Helper utilities
     * ----------------------------------------------------------------------- */
    /** Retrieve the private static final serverId field via reflection. */
    private static int getServerIdViaReflection() throws Exception {
        Field f = UniqueIdGenerator.class.getDeclaredField("serverId");
        f.setAccessible(true);
        return f.getInt(null);
    }

    /** Extract the “count” part from a getUniqueId() value.
     *  ID = time*100_000 + count*100 + serverId
     */
    private static int extractCountFromId(long id) {
        return (int) ((id / 100) % 1_000);
    }

    /** Extract the “count2” part from a getUniqueId19() value.
     *  ID = time*1_000_000 + count2*100 + serverId
     */
    private static int extractCount2FromId(long id) {
        return (int) ((id / 100) % 10_000);
    }

    /** Verify that the two‑digit serverId occupies the lowest two decimal digits. */
    private static void assertServerIdInId(long id, int expectedServerId) {
        int actual = (int) (id % 100);
        assertEquals("Server id (last two digits) mismatch", expectedServerId, actual);
    }

    /** -----------------------------------------------------------------------
     *  1. Public method signatures (verified via reflection)
     * ----------------------------------------------------------------------- */
    @Test
    public void testPublicMethodSignatures() {
        Set<String> expected = new HashSet<>(Arrays.asList(
                "public static long com.cedarsoftware.util.UniqueIdGenerator.getUniqueId()",
                "public static long com.cedarsoftware.util.UniqueIdGenerator.getUniqueId19()",
                "public static java.util.Date com.cedarsoftware.util.UniqueIdGenerator.getDate(long)",
                "public static java.util.Date com.cedarsoftware.util.UniqueIdGenerator.getDate19(long)"
        ));

        Set<String> actual = Arrays.stream(UniqueIdGenerator.class.getDeclaredMethods())
                .filter(m -> java.lang.reflect.Modifier.isPublic(m.getModifiers()))
                .map(m -> m.toString())
                .collect(Collectors.toSet());

        // Keep only the four methods we expect
        actual.retainAll(expected);
        assertEquals("Public method signatures do not match expected list", expected, actual);
    }

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests for getUniqueId()
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetUniqueIdBasic() throws Exception {
        long id = UniqueIdGenerator.getUniqueId();
        assertThat("ID should be positive", id, greaterThan(0L));

        int serverId = getServerIdViaReflection();
        assertServerIdInId(id, serverId);
    }

    @Test
    public void testGetUniqueIdIncreasingOrder() {
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID must be greater than first", second > first);
    }

    @Test
    public void testGetUniqueIdUniquenessAndMonotonicity() {
        int total = 2000;
        long previous = -1L;
        Set<Long> seen = new HashSet<>(total);
        for (int i = 0; i < total; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("IDs must be strictly increasing", id > previous);
            assertTrue("Duplicate ID detected", seen.add(id));
            previous = id;
        }
    }

    /** Verify count rollover after 1 000 IDs within the same millisecond. */
    @Test
    public void testGetUniqueIdCountRollover() throws Exception {
        // Capture a batch of IDs fast enough that many will share the same timestamp.
        List<Long> ids = new ArrayList<>(1105);
        for (int i = 0; i < 1105; i++) {
            ids.add(UniqueIdGenerator.getUniqueId());
        }

        // Find the first point where the count resets to 0 (i.e., count part becomes 0 again)
        int firstResetIndex = -1;
        for (int i = 1; i < ids.size(); i++) {
            int prevCount = extractCountFromId(ids.get(i - 1));
            int curCount = extractCountFromId(ids.get(i));
            if (prevCount == 999 && curCount == 0) {
                firstResetIndex = i;
                break;
            }
        }
        assertTrue("Count should roll over after 1000 IDs", firstResetIndex > 0);

        // Ensure that timestamps did not move backwards
        long tsPrev = ids.get(firstResetIndex - 1) / 100_000;
        long tsCur  = ids.get(firstResetIndex) / 100_000;
        assertTrue("Timestamp must not decrease on rollover", tsCur >= tsPrev);
    }

    /** -----------------------------------------------------------------------
     *  3. Basic functionality tests for getUniqueId19()
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetUniqueId19Basic() throws Exception {
        long id = UniqueIdGenerator.getUniqueId19();
        assertThat("ID should be positive", id, greaterThan(0L));

        int serverId = getServerIdViaReflection();
        assertServerIdInId(id, serverId);
    }

    @Test
    public void testGetUniqueId19IncreasingOrder() {
        long first = UniqueIdGenerator.getUniqueId19();
        long second = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID must be greater than first", second > first);
    }

    @Test
    public void testGetUniqueId19UniquenessAndMonotonicity() {
        int total = 5000;
        long previous = -1L;
        Set<Long> seen = new HashSet<>(total);
        for (int i = 0; i < total; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            assertTrue("IDs must be strictly increasing", id > previous);
            assertTrue("Duplicate ID detected", seen.add(id));
            previous = id;
        }
    }

    /** Verify count2 rollover after 10 000 IDs within the same millisecond. */
    @Test
    public void testGetUniqueId19CountRollover() {
        // Generate a batch larger than 10 000 to trigger the rollover.
        List<Long> ids = new ArrayList<>(10_050);
        for (int i = 0; i < 10_050; i++) {
            ids.add(UniqueIdGenerator.getUniqueId19());
        }

        int rolloverIdx = -1;
        for (int i = 1; i < ids.size(); i++) {
            int prev = extractCount2FromId(ids.get(i - 1));
            int cur  = extractCount2FromId(ids.get(i));
            if (prev == 9_999 && cur == 0) {
                rolloverIdx = i;
                break;
            }
        }
        assertTrue("Count2 should roll over after 10,000 IDs", rolloverIdx > 0);
    }

    /** -----------------------------------------------------------------------
     *  4. Date conversion tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetDateFromUniqueId() {
        long id = UniqueIdGenerator.getUniqueId();
        Date derived = UniqueIdGenerator.getDate(id);
        long expectedMillis = id / 100_000;
        assertEquals("Date milliseconds should match the ID's time component",
                expectedMillis, derived.getTime());
    }

    @Test
    public void testGetDateFromUniqueId19() {
        long id = UniqueIdGenerator.getUniqueId19();
        Date derived = UniqueIdGenerator.getDate19(id);
        long expectedMillis = id / 1_000_000;
        assertEquals("Date milliseconds should match the ID's time component (19 version)",
                expectedMillis, derived.getTime());
    }

    @Test
    public void testGetDateWithNegativeId() {
        // Negative IDs are not normally produced, but the conversion should still work.
        long negativeId = -123456789L;
        Date d = UniqueIdGenerator.getDate(negativeId);
        assertEquals("Negative ID conversion (getDate) must divide correctly",
                negativeId / 100_000, d.getTime());
    }

    @Test
    public void testGetDate19WithNegativeId() {
        long negativeId = -987654321L;
        Date d = UniqueIdGenerator.getDate19(negativeId);
        assertEquals("Negative ID conversion (getDate19) must divide correctly",
                negativeId / 1_000_000, d.getTime());
    }

    /** -----------------------------------------------------------------------
     *  5. Concurrency / thread‑safety tests
     * ----------------------------------------------------------------------- */
    @Test
    public void testConcurrentGenerationUniqueId() throws Exception {
        int threads = 8;
        int idsPerThread = 500;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        Set<Long> allIds = ConcurrentHashMap.newKeySet(threads * idsPerThread);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            tasks.add(() -> {
                for (int i = 0; i < idsPerThread; i++) {
                    long id = UniqueIdGenerator.getUniqueId();
                    allIds.add(id);
                }
                return null;
            });
        }

        exec.invokeAll(tasks);
        exec.shutdownNow();

        assertEquals("All IDs generated concurrently must be unique",
                threads * idsPerThread, allIds.size());

        // Verify global monotonicity after sorting.
        List<Long> sorted = new ArrayList<>(allIds);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue("Sorted IDs must be strictly increasing", sorted.get(i) > sorted.get(i - 1));
        }
    }

    @Test
    public void testConcurrentGenerationUniqueId19() throws Exception {
        int threads = 8;
        int idsPerThread = 2000;
        ExecutorService exec = Executors.newFixedThreadPool(threads);
        Set<Long> allIds = ConcurrentHashMap.newKeySet(threads * idsPerThread);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            tasks.add(() -> {
                for (int i = 0; i < idsPerThread; i++) {
                    long id = UniqueIdGenerator.getUniqueId19();
                    allIds.add(id);
                }
                return null;
            });
        }

        exec.invokeAll(tasks);
        exec.shutdownNow();

        assertEquals("All 19‑digit IDs generated concurrently must be unique",
                threads * idsPerThread, allIds.size());

        // Verify global monotonicity after sorting.
        List<Long> sorted = new ArrayList<>(allIds);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue("Sorted 19‑digit IDs must be strictly increasing", sorted.get(i) > sorted.get(i - 1));
        }
    }
}
