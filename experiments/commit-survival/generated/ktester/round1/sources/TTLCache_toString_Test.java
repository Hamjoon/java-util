package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class TTLCache_toString_Test {

    private TTLCache<Integer, String> cache;

    /**
     * Simple Set implementation whose iterator throws the supplied exception
     * on the first call to {@code hasNext()}.
     */
    private static class ThrowingSet<K, V> extends AbstractSet<Map.Entry<K, V>> {

        private final RuntimeException toThrow;

        ThrowingSet(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public Iterator<Entry<K, V>> iterator() {
            return new Iterator<>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    if (first) {
                        first = false;
                        throw toThrow;
                    }
                    return false;
                }

                @Override
                public Entry<K, V> next() {
                    throw new NoSuchElementException();
                }
            };
        }

        @Override
        public int size() {
            // size is irrelevant; iterator will throw before it matters
            return 1;
        }
    }

    /**
     * {@link Map.Entry} implementation that can be configured to throw from
     * {@code getKey()} or {@code getValue()}.
     */
    private static class BadEntry<K, V> implements Map.Entry<K, V> {

        private final boolean throwOnKey;

        private final boolean throwOnValue;

        BadEntry(boolean throwOnKey, boolean throwOnValue) {
            this.throwOnKey = throwOnKey;
            this.throwOnValue = throwOnValue;
        }

        @Override
        public K getKey() {
            if (throwOnKey) {
                throw new RuntimeException("forced exception from getKey()");
            }
            return null;
        }

        @Override
        public V getValue() {
            if (throwOnValue) {
                throw new RuntimeException("forced exception from getValue()");
            }
            return null;
        }

        @Override
        public V setValue(V value) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Create a fresh cache before each test. The TTL is long enough that entries
     * will not expire during the normal tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // 10‑second TTL, no size limit
        cache = new TTLCache<>(10_000L, -1);
    }

    /**
     * Clear the cache after each test so that no state leaks between tests.
     */
    @AfterEach
    void teardownAfterEach() {
        if (cache != null) {
            cache.clear();
        }
    }

    /**
     * Global resources – shut down the background purge thread after all tests.
     */
    @AfterAll
    static void teardownAfterAll() {
        TTLCache.shutdown();
    }

    @Test
    void testToStringEmptyCache() {
        // When the cache is empty, toString should return "{}"
        assertEquals("{}", cache.toString(), "toString() of an empty TTLCache should be {}");
    }

    @Test
    void testToStringWithMultipleEntries() {
        // Populate the cache with a few entries
        cache.put(1, "A");
        cache.put(2, "B");
        cache.put(3, "C");
        // The order of entries in the string is the iteration order of entrySet().
        // For a map backed by ConcurrentHashMap, order is not guaranteed, so we
        // verify the string contains each key‑value pair and the surrounding braces.
        String result = cache.toString();
        assertTrue(result.startsWith("{") && result.endsWith("}"), "Result should start with '{' and end with '}'");
        // Verify each entry appears exactly once (order‑agnostic)
        assertTrue(result.contains("1=A"));
        assertTrue(result.contains("2=B"));
        assertTrue(result.contains("3=C"));
        // Verify commas are correctly placed (there should be exactly two commas)
        int commaCount = result.length() - result.replace(",", "").length();
        assertEquals(2, commaCount, "There should be exactly two commas separating three entries");
    }

    @Test
    void testToStringAfterExpiration() throws InterruptedException {
        // Use a short TTL and a short cleanup interval so that entries expire quickly
        TTLCache<Integer, String> shortLivedCache = new TTLCache<>(200L, -1, 50L);
        shortLivedCache.put(10, "X");
        shortLivedCache.put(20, "Y");
        // Ensure entries are present initially
        assertEquals("{10=X, 20=Y}", shortLivedCache.toString().replaceAll("\\s+", ""), "Initial cache content");
        // Wait longer than the TTL so the purge task removes the entries
        Thread.sleep(300L);
        // After expiration the cache should be empty
        assertEquals("{}", shortLivedCache.toString(), "toString() should reflect an empty cache after entries have expired");
        // clean up the instance created in this test
        shortLivedCache.clear();
    }

    @Test
    void testToStringAfterRemovingEntry() {
        cache.put(5, "Foo");
        cache.put(6, "Bar");
        // remove one entry
        cache.remove(5);
        String result = cache.toString();
        // Only the remaining entry should be present
        assertEquals("{6=Bar}", result, "toString() should reflect the current content after a removal");
    }

//     @Test
//     void testToStringSingleEntry() {
//         cache.put("foo", "bar");
//         assertEquals("{foo=bar}", cache.toString(), "Single entry should be rendered exactly as {foo=bar}");
//     }

//     @Test
//     void testToStringMultipleEntriesExactOrder() {
//         // Although ConcurrentHashMap does not guarantee order, the test data
//         // inserts two entries and we verify both pairs and the comma separator.
//         cache.put("k1", "v1");
//         cache.put("k2", "v2");
//         String result = cache.toString();
//         assertTrue(result.startsWith("{") && result.endsWith("}"));
//         assertTrue(result.contains("k1=v1"));
//         assertTrue(result.contains("k2=v2"));
//         // there must be exactly one comma separating the two entries
//         int commaCount = result.length() - result.replace(",", "").length();
//         assertEquals(1, commaCount);
//     }

    @Test
    void testToStringNullKey() {
        cache.put(null, "someValue");
        assertEquals("{null=someValue}", cache.toString(), "Null key should be rendered as the literal \"null\"");
    }

//     @Test
//     void testToStringNullValue() {
//         cache.put("someKey", null);
//         assertEquals("{someKey=null}", cache.toString(), "Null value should be rendered as the literal \"null\"");
//     }

    @Test
    void testToStringNullKeyAndNullValue() {
        cache.put(null, null);
        assertEquals("{null=null}", cache.toString(), "Both key and value null should be rendered as \"null=null\"");
    }

//     @Test
//     void testToStringSpecialCharactersInKeyAndValue() {
//         cache.put("a,b", "{c}");
//         assertEquals("{a,b={c}}", cache.toString(), "Special characters must appear verbatim in the string representation");
//     }

//     @Test
//     void testToStringConcurrentModificationSafety() throws Exception {
//         // Populate cache with two entries
//         cache.put("x", "1");
//         cache.put("y", "2");
//         // Latch to make sure the background thread attempts modification while toString() holds the lock
//         CountDownLatch startModification = new CountDownLatch(1);
//         CountDownLatch modificationDone = new CountDownLatch(1);
//         Thread modifier = new Thread(() -> {
//             try {
//                 // Wait until toString() has started (it will release the latch)
//                 startModification.await();
//                 // This call will block until the lock inside toString() is released
//                 cache.put("z", "3");
//                 modificationDone.countDown();
//             } catch (InterruptedException ignored) {
//             }
//         });
//         modifier.start();
//         // Use reflection to acquire the private lock field
//         java.lang.reflect.Field lockField = TTLCache.class.getDeclaredField("lock");
//         lockField.setAccessible(true);
//         ReentrantLock lock = (ReentrantLock) lockField.get(cache);
//         String result;
//         lock.lock();
//         try {
//             // Signal the other thread that we are about to iterate
//             startModification.countDown();
//             // Call the actual method under test while holding the lock
//             result = cache.toString();
//         } finally {
//             lock.unlock();
//         }
//         // Wait for the modifier thread to finish its put()
//         assertTrue(modificationDone.await(2, TimeUnit.SECONDS), "Modifier thread should finish after toString() releases the lock");
//         // The result must contain only the original two entries (order not important)
//         assertTrue(result.startsWith("{") && result.endsWith("}"));
//         assertTrue(result.contains("x=1"));
//         assertTrue(result.contains("y=2"));
//         assertFalse(result.contains("z=3"), "Entry added during toString() must not appear in the snapshot");
//     }

    @Test
    void testToStringNullEntrySetThrowsNPE() {
        TTLCache<Integer, String> brokenCache = new TTLCache<Integer, String>(10_000L, -1) {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                // force NPE inside toString()
                return null;
            }
        };
        assertThrows(NullPointerException.class, brokenCache::toString, "When entrySet() returns null, toString() should throw NullPointerException");
    }

    @Test
    void testToStringEntrySetIteratorThrowsCME() {
        TTLCache<Integer, String> brokenCache = new TTLCache<Integer, String>(10_000L, -1) {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return new ThrowingSet<>(new ConcurrentModificationException());
            }
        };
        assertThrows(ConcurrentModificationException.class, brokenCache::toString, "Iterator that throws ConcurrentModificationException should be propagated");
    }

    @Test
    void testToStringEntrySetIteratorThrowsUOE() {
        TTLCache<Integer, String> brokenCache = new TTLCache<Integer, String>(10_000L, -1) {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return new ThrowingSet<>(new UnsupportedOperationException());
            }
        };
        assertThrows(UnsupportedOperationException.class, brokenCache::toString, "Iterator that throws UnsupportedOperationException should be propagated");
    }

    @Test
    void testToStringEntryGetKeyThrowsRuntimeException() {
        TTLCache<Integer, String> brokenCache = new TTLCache<Integer, String>(10_000L, -1) {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return Set.of(new BadEntry<>(true, false));
            }
        };
        assertThrows(RuntimeException.class, brokenCache::toString, "RuntimeException from entry.getKey() must be propagated");
    }

    @Test
    void testToStringEntryGetValueThrowsRuntimeException() {
        TTLCache<Integer, String> brokenCache = new TTLCache<Integer, String>(10_000L, -1) {

            @Override
            public Set<Entry<Integer, String>> entrySet() {
                return Set.of(new BadEntry<>(false, true));
            }
        };
        assertThrows(RuntimeException.class, brokenCache::toString, "RuntimeException from entry.getValue() must be propagated");
    }
}