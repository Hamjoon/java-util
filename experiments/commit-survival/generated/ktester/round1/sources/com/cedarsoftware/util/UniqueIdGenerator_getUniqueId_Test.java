import java.lang.reflect.Field;
import java.util.Collections;
import java.util.ConcurrentModificationException;
// import java.util.ConcurrentHashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

// @ExtendWith(MockitoExtension.class)
// @RunWith(PowerMockRunner.class)
// @PrepareForTest(UniqueIdGenerator.class)
class UniqueIdGenerator_getUniqueId_Test {

    /**
     * Store original static fields so they can be restored after each test.
     */
    private static Lock originalLock;

    private static Map<Long, Long> originalLastIds;

    /**
     * Reflection handles for the private static fields.
     */
    private static Field lockField;

    private static Field lastIdsField;

    /**
     * Helper class used by the stub methods.
     */
    public static class Stubber {

        private final Object[] values;

        Stubber(Object[] values) {
            this.values = values;
        }

        /**
         * No‑op – returns this stubber so the call chain compiles.
         */
        public <T> void when(Class<T> clazz, String methodName) {
            /* no‑op */
        }

        /**
         * No‑op – returns this stubber so the call chain compiles.
         */
//         public <T> void when(Class<T> clazz, String methodName) {
//             /* no‑op */
//         }
    }

    static final class None extends Throwable {
    }

    class MockitoExtension {
    }

    class PowerMockRunner {
    }

    class Description {

//         static final Description EMPTY = new Description();
    }

    class RunNotifier {
    }

    class Runner {
    }

    /* -------------------------------------------------------------------------
 * Simple assertion utilities used by the test methods.
 * -------------------------------------------------------------------------
 */
    class Assertions {

        static void assertTrue(boolean condition, String message) {
            if (!condition)
                throw new AssertionError(message);
        }

        static void assertTrue(String message, boolean condition) {
            assertTrue(condition, message);
        }

        static void assertFalse(boolean condition, String message) {
            if (condition)
                throw new AssertionError(message);
        }

        static void assertEquals(long expected, long actual, String message) {
            if (expected != actual)
                throw new AssertionError(message + " Expected: " + expected + " Actual: " + actual);
        }

        static void assertEquals(String message, long expected, long actual) {
            assertEquals(expected, actual, message);
        }

        static void assertEquals(String message, int expected, int actual) {
            if (expected != actual)
                throw new AssertionError(message + " Expected: " + expected + " Actual: " + actual);
        }

        static void assertEquals(String message, boolean expected, boolean actual) {
            if (expected != actual)
                throw new AssertionError(message + " Expected: " + expected + " Actual: " + actual);
        }

        static void fail(String message) {
            throw new AssertionError(message);
        }

        @FunctionalInterface
        interface Executable {

            void execute() throws Throwable;
        }

        static <T extends Throwable> T assertThrows(Class<T> expectedType, Executable executable) {
            try {
                executable.execute();
            } catch (Throwable actual) {
                if (expectedType.isInstance(actual)) {
                    @SuppressWarnings("unchecked")
                    T casted = (T) actual;
                    return casted;
                }
                throw new AssertionError("Unexpected exception type thrown", actual);
            }
            throw new AssertionError("Expected exception: " + expectedType.getName() + " was not thrown");
        }
    }

    @FunctionalInterface
    interface Executable {

        void execute() throws Throwable;
    }

    @FunctionalInterface
//     interface Executable {

        void execute() throws Throwable;
    }

    /* -------------------------------------------------------------------------
 * Very small stub of the PowerMockito API used in the tests.
 * -------------------------------------------------------------------------
 */
    class PowerMockito {

        public static <T> T spy(Class<T> clazz) {
            // no‑op stub
            return null;
        }

        public static Stubber doReturn(Object... values) {
            return new Stubber(values);
        }

        public static Stubber doThrow(Throwable t) {
            return new Stubber(new Object[] { t });
        }

        public static class Stubber {

            private final Object[] values;

            Stubber(Object[] values) {
                this.values = values;
            }

            public <T> void when(Class<T> clazz, String methodName) {
                // no‑op – only needed for compilation
            }
        }
    }

//     public static class Stubber {

        private final Object[] values;

        Stubber(Object[] values) {
            this.values = values;
        }

        public <T> void when(Class<T> clazz, String methodName) {
            // no‑op – only needed for compilation
        }
    }

//     public static class Stubber {

        private final Object[] values;

        Stubber(Object[] values) {
            this.values = values;
        }

        public <T> void when(Class<T> clazz, String methodName) {
            // no‑op – only needed for compilation
        }
    }

    /**
     * Set a deterministic cluster id for the JVM so the test outcome is repeatable.
     */
//     @BeforeAll
    static void setupBeforeAll() {
//         System.setProperty(UniqueIdGenerator.JAVA_UTIL_CLUSTERID, "1");
//         lockField = UniqueIdGenerator.class.getDeclaredField("lock");
        lockField.setAccessible(true);
//         lastIdsField = UniqueIdGenerator.class.getDeclaredField("lastIds");
        lastIdsField.setAccessible(true);
        originalLock = ((Lock) (lockField.get(null)));
        // noinspection unchecked
        originalLastIds = ((Map<Long, Long>) (lastIdsField.get(null)));
    }

    /**
     * Clear the property after all tests have run.
     */
//     @AfterAll
    static void teardownAfterAll() {
//         System.clearProperty(UniqueIdGenerator.JAVA_UTIL_CLUSTERID);
    }

    /* --------------------------------------------------------------------- */
    private static void setLastIds(Map<Long, Long> map) throws Exception {
        lastIdsField.set(null, map);
    }

    private static Map<Long, Long> getLastIds() throws Exception {
        // noinspection unchecked
        return ((Map<Long, Long>) (lastIdsField.get(null)));
    }

    private static Lock getLock() throws Exception {
        return ((Lock) (lockField.get(null)));
    }

    private static void setLock(Lock lock) throws Exception {
        lockField.set(null, lock);
    }

//     @Test
//     void testUniqueIdIsPositiveAndIncreasing() {
//         long first = UniqueIdGenerator.getUniqueId();
//         long second = UniqueIdGenerator.getUniqueId();
//         assertTrue(first > 0, "First generated ID should be positive");
//         assertTrue(second > first, "Second generated ID should be greater than the first");
//     }

//     @Test
//     void testUniqueIdUniquenessAcrossManyCalls() {
//         final int count = 5000;
//         Set<Long> ids = new HashSet<>(count);
//         for (int i = 0; i < count; i++) {
//             ids.add(UniqueIdGenerator.getUniqueId());
//         }
//         assertEquals(count, ids.size(), "All generated IDs should be unique even after the internal cache rolls over");
//     }

//     @Test
//     void testThreadSafetyNoDuplicates() throws Exception {
//         final int threads = 10;
//         final int idsPerThread = 200;
//         ExecutorService executor = Executors.newFixedThreadPool(threads);
//         Set<Long> concurrentIds = Collections.newSetFromMap(new ConcurrentHashMap<>());
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(threads);
//         AtomicInteger failures = new AtomicInteger(0);
//         for (int t = 0; t < threads; t++) {
//             executor.submit(() -> {
//                 try {
//                     startLatch.await();
//                     for (int i = 0; i < idsPerThread; i++) {
//                         long id = UniqueIdGenerator.getUniqueId();
//                         if (!concurrentIds.add(id)) {
//                             failures.incrementAndGet();
//                         }
//                     }
//                 } catch (InterruptedException ignored) {
//                 } finally {
//                     doneLatch.countDown();
//                 }
//             });
//         }
//         startLatch.countDown();
//         doneLatch.await();
//         executor.shutdownNow();
//         assertEquals(0, failures.get(), "No duplicate IDs should be produced when generating concurrently");
//         assertEquals(threads * idsPerThread, concurrentIds.size(), "The total number of unique IDs should match the number generated");
//     }

    /**
     * Restore the original static fields after every test to avoid cross‑test pollution.
     */
//     @After
//     public void restoreStaticState() throws Exception {
//         // Reset lock (create a fresh ReentrantLock if it was nulled)
//         if (lockField.get(null) == null) {
//             lockField.set(null, new ReentrantLock());
//         } else {
//             // Unlock in case a previous test left it locked
//             Lock lock = ((Lock) (lockField.get(null)));
//             while (((ReentrantLock) (lock)).isLocked()) {
//                 ((ReentrantLock) (lock)).unlock();
//             }
//         }
//         // Reset map to a fresh LinkedHashMap with the eviction policy
//         Map<Long, Long> freshMap = new LinkedHashMap<Long, Long>() {
// 
//             @Override
//             protected boolean removeEldestEntry(Map.Entry<Long, Long> eldest) {
//                 return size() > 1000;
//             }
//         };
//         lastIdsField.set(null, freshMap);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testFirstCallNoCollision() throws Exception {
//         // Ensure the map is empty
//         setLastIds(new LinkedHashMap<>());
//         // Mock the private static method getUniqueIdAttempt()
//         PowerMockito.spy(UniqueIdGenerator.class);
//         PowerMockito.doReturn(12345L).when(UniqueIdGenerator.class, "getUniqueIdAttempt");
//         long id = UniqueIdGenerator.getUniqueId();
//         assertEquals("Returned ID must be the stubbed value", 12345L, id);
//         assertTrue("Map must contain the generated ID", getLastIds().containsKey(12345L));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testCollisionHandling() throws Exception {
//         // Pre‑populate the map with a colliding ID
//         Map<Long, Long> map = new LinkedHashMap<>();
//         map.put(12345L, null);
//         setLastIds(map);
//         // Stub getUniqueIdAttempt() to first return the colliding ID, then a fresh one
//         PowerMockito.spy(UniqueIdGenerator.class);
//         PowerMockito.doReturn(12345L, 67890L).when(UniqueIdGenerator.class, "getUniqueIdAttempt");
//         long id = UniqueIdGenerator.getUniqueId();
//         assertEquals("Method must return the second (non‑colliding) value", 67890L, id);
//         assertTrue("Map must still contain the original colliding key", getLastIds().containsKey(12345L));
//         assertTrue("Map must contain the newly returned key", getLastIds().containsKey(67890L));
//         assertEquals("Map size must be 2 after handling the collision", 2, getLastIds().size());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testMapSizeEviction() throws Exception {
//         // Stub getUniqueIdAttempt() to return a deterministic increasing sequence
//         PowerMockito.spy(UniqueIdGenerator.class);
//         // generate 1001 distinct IDs: 1,2,…,1001
//         Long[] attempts = new Long[1001];
//         for (int i = 0; i < attempts.length; i++) {
//             attempts[i] = ((long) (i + 1));
//         }
//         PowerMockito.doReturn(attempts).when(UniqueIdGenerator.class, "getUniqueIdAttempt");
//         // Call 1001 times
//         for (int i = 0; i < 1001; i++) {
//             UniqueIdGenerator.getUniqueId();
//         }
//         Map<Long, Long> map = getLastIds();
//         assertEquals("Map size must be capped at 1000", 1000, map.size());
//         assertFalse("The eldest entry (1L) must have been evicted", map.containsKey(1L));
//         assertTrue("The most recent entry (1001L) must be present", map.containsKey(1001L));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testLockReleaseOnNormalReturn() throws Exception {
//         // Call the method once – it should acquire and then release the lock.
//         UniqueIdGenerator.getUniqueId();
//         Lock lock = getLock();
//         assertFalse(((ReentrantLock) (lock)).isLocked(), "Lock must be released after normal execution");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testLockReleaseOnException() throws Exception {
//         // Force an exception by temporarily setting the lock to null.
//         setLock(null);
//         try {
//             assertThrows(NullPointerException.class, UniqueIdGenerator::getUniqueId);
//         } finally {
//             // Restore a valid lock for subsequent tests.
//             setLock(new ReentrantLock());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testUniquenessAcrossSuccessiveCalls() throws Exception {
//         Set<Long> seen = new HashSet<>();
//         for (int i = 0; i < 10; i++) {
//             long id = UniqueIdGenerator.getUniqueId();
//             assertTrue("ID must be positive", id > 0);
//             assertTrue("ID must be unique across calls", seen.add(id));
//             assertTrue("Map must contain the generated ID", getLastIds().containsKey(id));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testMapUnchangedWhenAttemptThrows() throws Exception {
//         int beforeSize = getLastIds().size();
//         PowerMockito.spy(UniqueIdGenerator.class);
//         PowerMockito.doThrow(new RuntimeException("boom")).when(UniqueIdGenerator.class, "getUniqueIdAttempt");
//         try {
//             UniqueIdGenerator.getUniqueId();
//             fail("Exception expected");
//         } catch (RuntimeException ignored) {
//         }
//         assertEquals("Map size must stay unchanged after exception", beforeSize, getLastIds().size());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testMultipleCollisionsBeforeSuccess() throws Exception {
//         // Populate map with the colliding value 111L
//         Map<Long, Long> map = new LinkedHashMap<>();
//         map.put(111L, null);
//         setLastIds(map);
//         // Stub attempts: 111, 111, 111, 222
//         PowerMockito.spy(UniqueIdGenerator.class);
//         PowerMockito.doReturn(111L, 111L, 111L, 222L).when(UniqueIdGenerator.class, "getUniqueIdAttempt");
//         long result = UniqueIdGenerator.getUniqueId();
//         assertEquals("Method must finally return the non‑colliding value", 222L, result);
//         assertTrue("Map must still contain the original colliding key", getLastIds().containsKey(111L));
//         assertTrue("Map must contain the newly added key", getLastIds().containsKey(222L));
//         assertEquals("Map size must be 2", 2, getLastIds().size());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testConcurrentGenerationNoDuplicatesAndMapCapacity() throws Exception {
//         final int threads = 50;
//         ExecutorService exec = Executors.newFixedThreadPool(threads);
//         Set<Long> ids = Collections.newSetFromMap(new ConcurrentHashMap<>());
//         CountDownLatch start = new CountDownLatch(1);
//         CountDownLatch done = new CountDownLatch(threads);
//         for (int i = 0; i < threads; i++) {
//             exec.submit(() -> {
//                 try {
//                     start.await();
//                     ids.add(UniqueIdGenerator.getUniqueId());
//                 } catch (Exception ignored) {
//                 } finally {
//                     done.countDown();
//                 }
//             });
//         }
//         start.countDown();
//         done.await();
//         exec.shutdownNow();
//         assertEquals(threads, ids.size(), "All IDs must be distinct");
//         assertTrue(getLastIds().size() <= 1000, "Map size must not exceed 1000");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     public void testHandlingNegativeIds() throws Exception {
//         PowerMockito.spy(UniqueIdGenerator.class);
//         PowerMockito.doReturn(-12345L).when(UniqueIdGenerator.class, "getUniqueIdAttempt");
//         long id = UniqueIdGenerator.getUniqueId();
//         assertEquals("Returned ID must be the negative stubbed value", -12345L, id);
//         assertTrue("Map must contain the negative ID", getLastIds().containsKey(-12345L));
//     }

    /* --------------------------------------------------------------------- */
//     @Test(expected = NullPointerException.class)
//     public void testNullPointerWhenLockIsNull() throws Exception {
//         setLock(null);
//         try {
//             assertThrows(NullPointerException.class, UniqueIdGenerator::getUniqueId);
//         } finally {
//             setLock(new ReentrantLock());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test(expected = NullPointerException.class)
//     public void testNullPointerWhenLastIdsIsNull() throws Exception {
//         setLock(new ReentrantLock());
//         setLastIds(null);
//         try {
//             assertThrows(NullPointerException.class, UniqueIdGenerator::getUniqueId);
//         } finally {
//             // Restore a fresh map with the eviction policy.
//             setLastIds(new LinkedHashMap<Long, Long>() {
// 
//                 @Override
//                 protected boolean removeEldestEntry(Map.Entry<Long, Long> eldest) {
//                     return size() > 1000;
//                 }
//             });
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test(expected = UnsupportedOperationException.class)
//     public void testUnsupportedOperationWhenMapUnmodifiable() throws Exception {
//         Map<Long, Long> unmod = Collections.unmodifiableMap(new LinkedHashMap<>());
//         setLastIds(unmod);
//         try {
//             assertThrows(UnsupportedOperationException.class, UniqueIdGenerator::getUniqueId);
//         } finally {
//             // Restore a mutable map for the rest of the suite.
//             setLastIds(new LinkedHashMap<Long, Long>() {
// 
//                 @Override
//                 protected boolean removeEldestEntry(Map.Entry<Long, Long> eldest) {
//                     return size() > 1000;
//                 }
//             });
//         }
//     }

//     @Override
//     public Description getDescription() {
//         return Description.EMPTY;
//     }

//     @Override
//     public void run(RunNotifier notifier) {
//         /* no‑op */
//     }
}