package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TTLCache_containsValue_Test {

    private TTLCache<Integer, String> ttlCache;

    /* -----------------------------------------------------------
     *  Helper class for the "equals throws" test case
     * ----------------------------------------------------------- */
    private static final class FaultyEquals {

        @Override
        public boolean equals(Object obj) {
            throw new RuntimeException("Deliberate equals failure");
        }

        @Override
        public int hashCode() {
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // TTL of 10 seconds, no size limit, default cleanup interval (60 s)
        ttlCache = new TTLCache<>(10_000L, -1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the cache is cleared so that subsequent tests start clean.
        if (ttlCache != null) {
            ttlCache.clear();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared purge‑task thread used by all TTLCache instances.
        TTLCache.shutdown();
    }

    @Test
    void containsValue_returnsTrueWhenValueIsPresent() {
        ttlCache.put(1, "Alpha");
        ttlCache.put(2, "Beta");
        ttlCache.put(3, "Gamma");
        assertTrue(ttlCache.containsValue("Alpha"));
        assertTrue(ttlCache.containsValue("Beta"));
        assertTrue(ttlCache.containsValue("Gamma"));
        assertFalse(ttlCache.containsValue("Delta"));
    }

    @Test
    void containsValue_handlesNullValues() {
        ttlCache.put(1, null);
        ttlCache.put(2, "NotNull");
        assertTrue(ttlCache.containsValue(null));
        assertTrue(ttlCache.containsValue("NotNull"));
        assertFalse(ttlCache.containsValue("Missing"));
    }

    @Test
    void containsValue_returnsFalseAfterEntryExpires() throws InterruptedException {
        ttlCache = new TTLCache<>(200L, -1, 50L);
        ttlCache.put(1, "SoonGone");
        ttlCache.put(2, "AlsoGone");
        assertTrue(ttlCache.containsValue("SoonGone"));
        assertTrue(ttlCache.containsValue("AlsoGone"));
        Thread.sleep(300L);
        assertFalse(ttlCache.containsValue("SoonGone"));
        assertFalse(ttlCache.containsValue("AlsoGone"));
        assertFalse(ttlCache.containsValue("AnythingElse"));
    }

    @Test
    void containsValue_usesObjectsEqualsSemantics() {
        ttlCache.put(1, new StringBuilder("builder").toString());
        ttlCache.put(2, "builder");
        assertTrue(ttlCache.containsValue("builder"));
        assertFalse(ttlCache.containsValue(new StringBuilder("builder")));
    }

    @Test
    void containsValue_valuePresent_sameInstance() {
        String same = "testString";
        ttlCache.put(1, same);
        assertTrue(ttlCache.containsValue(same), "Exact same instance should be found");
    }

//     @Test
//     void containsValue_valuePresent_differentButEqualInstance() {
//         Integer stored = Integer.valueOf(42);
//         ttlCache.put(1, stored);
//         Integer search = Integer.valueOf(42);
//         assertTrue(ttlCache.containsValue(search), "Different Integer instance with same value should be found");
//     }

    @Test
    void containsValue_valueNotPresent() {
        ttlCache.put(1, "alpha");
        ttlCache.put(2, "beta");
        assertFalse(ttlCache.containsValue("absent"));
    }

    @Test
    void containsValue_nullValuePresent() {
        ttlCache.put(1, null);
        assertTrue(ttlCache.containsValue(null));
    }

    @Test
    void containsValue_nullValueAbsent() {
        ttlCache.put(1, "notNull");
        assertFalse(ttlCache.containsValue(null));
    }

    @Test
    void containsValue_emptyCache() {
        assertTrue(ttlCache.isEmpty(), "Cache should be empty before test");
        assertFalse(ttlCache.containsValue("any"));
    }

    @Test
    void containsValue_differentStringInstanceEqualContent() {
        String stored = new String("sample");
        ttlCache.put(1, stored);
        String search = new String("sample");
        assertTrue(ttlCache.containsValue(search));
    }

//     @Test
//     void containsValue_dateEqualDifferentInstance() {
//         Date stored = new Date(1000L);
//         ttlCache.put(1, stored);
//         Date search = new Date(1000L);
//         assertTrue(ttlCache.containsValue(search));
//     }

//     @Test
//     void containsValue_doubleNaN() {
//         ttlCache.put(1, Double.NaN);
//         assertTrue(ttlCache.containsValue(Double.NaN));
//     }

//     @Test
//     void containsValue_booleanTrue() {
//         ttlCache.put(1, Boolean.TRUE);
//         assertTrue(ttlCache.containsValue(true));
//     }

//     @Test
//     void containsValue_multipleEntries_earlyExit() {
//         ttlCache.put(1, "a");
//         ttlCache.put(2, "b");
//         ttlCache.put(3, 42);
//         ttlCache.put(4, "d");
//         assertTrue(ttlCache.containsValue(42));
//     }

    @Test
    void containsValue_cacheMapIsNull_throwsNPE() throws Exception {
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, null);
        assertThrows(NullPointerException.class, () -> ttlCache.containsValue("any"), "When internal cacheMap is null a NullPointerException should be thrown");
    }

    @Test
    void containsValue_nullEntryInCacheMapValues_throwsNPE() throws Exception {
        // Mock a ConcurrentMap that returns a collection containing a single null entry.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> mockMap = mock(ConcurrentMap.class);
        Collection<Object> values = Collections.singletonList(null);
        when(mockMap.values()).thenReturn(values);
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        assertThrows(NullPointerException.class, () -> ttlCache.containsValue("test"), "Iterating over a null CacheEntry should result in NPE");
    }

    @Test
    void containsValue_entryWithNullNode_throwsNPE() throws Exception {
        // Obtain the private CacheEntry class via reflection.
        Class<?> entryClass = Class.forName("com.cedarsoftware.util.TTLCache$CacheEntry");
        // Create a mock of that class.
        Object mockEntry = mock(entryClass);
        // Force its 'node' field to be null.
        Field nodeField = entryClass.getDeclaredField("node");
        nodeField.setAccessible(true);
        nodeField.set(mockEntry, null);
        // Mock a map that returns a collection containing the malformed entry.
        @SuppressWarnings("unchecked")
        ConcurrentMap<Integer, Object> mockMap = mock(ConcurrentMap.class);
        Collection<Object> values = Collections.singletonList(mockEntry);
        when(mockMap.values()).thenReturn(values);
        // Inject the mock map.
        Field mapField = TTLCache.class.getDeclaredField("cacheMap");
        mapField.setAccessible(true);
        mapField.set(ttlCache, mockMap);
        assertThrows(NullPointerException.class, () -> ttlCache.containsValue("sample"), "Accessing entry.node.value when node is null should throw NPE");
    }

//     @Test
//     void containsValue_entryValueEqualsThrowsRuntimeException() {
//         FaultyEquals faulty = new FaultyEquals();
//         ttlCache.put(1, faulty);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ttlCache.containsValue(new FaultyEquals()), "Exception from value.equals should propagate");
//         assertEquals("Deliberate equals failure", ex.getMessage());
//     }
}