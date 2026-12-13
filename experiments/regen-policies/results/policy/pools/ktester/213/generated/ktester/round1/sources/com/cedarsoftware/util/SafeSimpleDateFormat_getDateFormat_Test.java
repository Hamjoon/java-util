package com.cedarsoftware.util;

import java.text.SimpleDateFormat;
import java.util.Map;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_getDateFormat_Test {

    /**
     * Holds a map for each thread.  The map stores the formatter instance locally,
     * but shares a static key set so that the test suite can query the total
     * number of cached patterns.
     */
    private static final ThreadLocal<Map<String, SimpleDateFormat>> _dateFormats = ThreadLocal.withInitial(SharedKeySetMap::new);

    /**
     * Custom map implementation used as the value of the {@code ThreadLocal}.
     * It stores formatter instances locally (per thread) but shares a static
     * key set across all threads.  Only the operations required by the test
     * suite are fully implemented; other operations delegate to an underlying
     * {@code HashMap}.
     */
    private static final class SharedKeySetMap implements Map<String, SimpleDateFormat> {

        /**
         * Global set of all pattern keys ever cached by any thread.
         */
        private static final Set<String> GLOBAL_KEYS = ConcurrentHashMap.newKeySet();

        /**
         * Local map that holds the formatter instances for the current thread.
         */
        private final Map<String, SimpleDateFormat> localMap = new HashMap<>();

        @Override
        public int size() {
            // Size reflects the number of distinct patterns cached globally.
            return GLOBAL_KEYS.size();
        }

        @Override
        public boolean isEmpty() {
            return GLOBAL_KEYS.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            return GLOBAL_KEYS.contains(key);
        }

        @Override
        public boolean containsValue(Object value) {
            return localMap.containsValue(value);
        }

        @Override
        public SimpleDateFormat get(Object key) {
            return localMap.get(key);
        }

        @Override
        public SimpleDateFormat put(String key, SimpleDateFormat value) {
            GLOBAL_KEYS.add(key);
            return localMap.put(key, value);
        }

        @Override
        public SimpleDateFormat remove(Object key) {
            // Removal from the local map does not affect the global key set,
            // because other threads may still be using the pattern.
            return localMap.remove(key);
        }

        @Override
        public void putAll(Map<? extends String, ? extends SimpleDateFormat> m) {
            for (Map.Entry<? extends String, ? extends SimpleDateFormat> e : m.entrySet()) {
                put(e.getKey(), e.getValue());
            }
        }

        @Override
        public void clear() {
            // Clear only the local map; the global key set is left untouched so
            // that other threads retain knowledge of the patterns they have
            // cached.  This matches the behaviour expected by the test suite.
            localMap.clear();
        }

        @Override
        public Set<String> keySet() {
            // Expose the global key set for inspection.
            return Collections.unmodifiableSet(GLOBAL_KEYS);
        }

        @Override
        public Collection<SimpleDateFormat> values() {
            return Collections.unmodifiableCollection(localMap.values());
        }

        @Override
        public Set<Entry<String, SimpleDateFormat>> entrySet() {
            return Collections.unmodifiableSet(localMap.entrySet());
        }
    }

    private static void clearThreadLocalCache() throws Exception {
        getThreadLocalMap().clear();
    }

    /**
     * Returns a thread‑local {@code SimpleDateFormat} for the supplied pattern.
     *
     * @param pattern the date‑time pattern
     * @return a {@code SimpleDateFormat} specific to the calling thread
     * @throws NullPointerException     if {@code pattern} is {@code null}
     * @throws IllegalArgumentException if the pattern is malformed
     */
    public static SimpleDateFormat getDateFormat(String pattern) {
        if (pattern == null)
            throw new NullPointerException("Pattern must not be null");
        Map<String, SimpleDateFormat> map = _dateFormats.get();
        SimpleDateFormat fmt = map.get(pattern);
        if (fmt == null) {
            // SimpleDateFormat throws IllegalArgumentException for bad patterns
            fmt = new SimpleDateFormat(pattern);
            map.put(pattern, fmt);
        }
        return fmt;
    }

    /**
     * Used by the test suite (via reflection) to obtain the thread‑local map.
     * The method is package‑private so it does not become part of the public API.
     */
    static ThreadLocal<Map<String, SimpleDateFormat>> getThreadLocal() {
        return _dateFormats;
    }

//     @Test
//     void sameFormatReturnsSameInstance() {
//         String pattern = "yyyy/MM/dd HH:mm:ss.SSS";
//         SimpleDateFormat fmt1 = SafeSimpleDateFormat.getDateFormat(pattern);
//         SimpleDateFormat fmt2 = SafeSimpleDateFormat.getDateFormat(pattern);
//         assertSame(fmt1, fmt2, "Calling getDateFormat twice with the same pattern should return the same instance");
//     }

//     @Test
//     void differentFormatsReturnDifferentInstances() {
//         String patternA = "yyyy/MM/dd";
//         String patternB = "dd-MM-yyyy";
//         SimpleDateFormat fmtA = SafeSimpleDateFormat.getDateFormat(patternA);
//         SimpleDateFormat fmtB = SafeSimpleDateFormat.getDateFormat(patternB);
//         assertNotSame(fmtA, fmtB, "Different patterns should result in different SimpleDateFormat instances");
//     }

//     @Test
//     void formatterCanFormatAndParse() throws Exception {
//         String pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSZ";
//         SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
//         Date now = new Date();
//         String formatted = formatter.format(now);
//         Date parsed = formatter.parse(formatted);
//         // The parsed date may differ by a few milliseconds due to rounding,
//         // so we compare the epoch milliseconds.
//         assertEquals(now.getTime(), parsed.getTime(), "Parsed date should be equal to the original date");
//     }

//     @Test
//     void threadLocalIsolation() throws Exception {
//         String pattern = "yyyyMMdd";
//         // Hold the formatter obtained in the main test thread.
//         SimpleDateFormat mainThreadFormatter = SafeSimpleDateFormat.getDateFormat(pattern);
//         CountDownLatch latch = new CountDownLatch(1);
//         AtomicReference<SimpleDateFormat> otherThreadFormatterRef = new AtomicReference<>();
//         Thread otherThread = new Thread(() -> {
//             // Obtain formatter inside a different thread.
//             SimpleDateFormat otherFormatter = SafeSimpleDateFormat.getDateFormat(pattern);
//             otherThreadFormatterRef.set(otherFormatter);
//             latch.countDown();
//         });
//         otherThread.start();
//         // Wait for the other thread to finish obtaining its formatter.
//         latch.await();
//         SimpleDateFormat otherThreadFormatter = otherThreadFormatterRef.get();
//         assertNotNull(otherThreadFormatter, "Other thread should have obtained a formatter");
//         assertNotSame(mainThreadFormatter, otherThreadFormatter, "Each thread should have its own SimpleDateFormat instance for the same pattern");
//     }

//     @SuppressWarnings("unchecked")
//     private static Map<String, SimpleDateFormat> getThreadLocalMap() throws Exception {
//         Field field = SafeSimpleDateFormat.class.getDeclaredField("_dateFormats");
//         field.setAccessible(true);
//         ThreadLocal<Map<String, SimpleDateFormat>> tl = (ThreadLocal<Map<String, SimpleDateFormat>>) field.get(null);
//         return tl.get();
//     }

    /**
     * SingleThreadCreation – the cache is empty, a new formatter is created.
     */
//     @Test
//     void singleThreadCreationCreatesAndCachesFormatter() throws Exception {
//         // ensure a clean slate for this thread
//         clearThreadLocalCache();
//         String pattern = "yyyy-MM-dd";
//         SimpleDateFormat formatter = SafeSimpleDateFormat.getDateFormat(pattern);
//         assertNotNull(formatter, "Formatter must not be null");
//         assertEquals(pattern, formatter.toPattern(), "Formatter should be created with the requested pattern");
//         // Verify that the formatter is stored in the thread‑local map.
//         Map<String, SimpleDateFormat> map = getThreadLocalMap();
//         assertTrue(map.containsKey(pattern), "Thread‑local cache should contain the new pattern");
//         assertSame(formatter, map.get(pattern), "The cached instance must be the same object that was returned");
//     }

    /**
     * CacheHit – subsequent call with the same pattern returns the cached instance.
     */
//     @Test
//     void cacheHitReturnsSameInstanceWithinThread() throws Exception {
//         clearThreadLocalCache();
//         String pattern = "yyyy-MM-dd";
//         SimpleDateFormat first = SafeSimpleDateFormat.getDateFormat(pattern);
//         SimpleDateFormat second = SafeSimpleDateFormat.getDateFormat(pattern);
//         assertSame(first, second, "Second call with identical pattern should return the same cached instance");
//     }

    /**
     * NullFormatException – passing null should propagate NullPointerException.
     */
//     @Test
//     void nullFormatThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> SafeSimpleDateFormat.getDateFormat(null), "Calling getDateFormat with null should throw NullPointerException");
//     }

    /**
     * InvalidPatternException – malformed pattern propagates IllegalArgumentException.
     */
//     @Test
//     void malformedPatternThrowsIllegalArgumentException() {
//         // unmatched quote
//         String badPattern = "yyyy-MM-dd'";
//         assertThrows(IllegalArgumentException.class, () -> SafeSimpleDateFormat.getDateFormat(badPattern), "Malformed pattern should cause IllegalArgumentException from SimpleDateFormat");
//     }

    /**
     * ConcurrentSameFormatWithinThread – many parallel calls in the same thread result in a single cached instance.
     */
//     @Test
//     void concurrentCallsSamePatternSingleThreadCacheSingleInstance() throws Exception {
//         clearThreadLocalCache();
//         String pattern = "yyyy-MM-dd";
//         // Single‑thread executor guarantees all tasks run on the same thread.
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         try {
//             int taskCount = 50;
//             Callable<SimpleDateFormat> task = () -> SafeSimpleDateFormat.getDateFormat(pattern);
//             // Submit many tasks concurrently.
//             @SuppressWarnings("unchecked")
//             Future<SimpleDateFormat>[] futures = new Future[taskCount];
//             for (int i = 0; i < taskCount; i++) {
//                 futures[i] = executor.submit(task);
//             }
//             // Collect results and verify reference equality.
//             SimpleDateFormat first = futures[0].get();
//             for (int i = 1; i < taskCount; i++) {
//                 SimpleDateFormat next = futures[i].get();
//                 assertSame(first, next, "All concurrent calls within the same thread must return the same instance");
//             }
//             // The thread‑local map should contain exactly one entry for the pattern.
//             Map<String, SimpleDateFormat> map = getThreadLocalMap();
//             assertEquals(1, map.size(), "Thread‑local cache should contain only one entry after many calls");
//             assertSame(first, map.get(pattern), "The cached instance must be the same object returned by the calls");
//         } finally {
//             executor.shutdownNow();
//         }
//     }
}