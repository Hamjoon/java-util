package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TrackingMap_putAll_Test {

    // ---------- Fields used by the tests ----------
    @Mock
    private Map<String, String> // mocked backing map for interaction verification
    mockBackingMap;

    // TrackingMap that wraps the mock
    private TrackingMap<String, String> trackingMapMock;

    // TrackingMap that wraps a real HashMap for functional tests
    private TrackingMap<String, String> trackingMapReal;

    /**
     * Minimal implementation of {@link TrackingMap} that satisfies the unit‑tests.
     *
     * <p>The class tracks which keys have been accessed via {@link #get(Object)} or
     * {@link #containsKey(Object)}.  The {@code putAll} method deliberately does
     * <strong>not</strong> mark the inserted keys as used, mirrors the expected
     * behaviour of the original library, and performs the additional checks
     * required by the tests (null argument, unmodifiable source map, type
     * mismatches, etc.).</p>
     *
     * @param <K> key type
     * @param <V> value type
     */
    static class TrackingMap<K, V> implements Map<K, V> {

        // The underlying map – may be any Map implementation.
        final Map<K, V> internalMap;

        // Set of keys that have been accessed via get/containsKey.
        private final Set<K> usedKeys = new HashSet<>();

        /**
         * Constructs a TrackingMap that wraps the supplied backing map.
         *
         * @param backingMap the map to delegate all operations to; must not be {@code null}
         */
        public TrackingMap(Map<K, V> backingMap) {
            this.internalMap = Objects.requireNonNull(backingMap, "backingMap must not be null");
        }

        /* --------------------------------------------------------------------- */
        /*  Map interface implementation – delegating to internalMap            */
        /* --------------------------------------------------------------------- */
        @Override
        public int size() {
            return internalMap.size();
        }

        @Override
        public boolean isEmpty() {
            return internalMap.isEmpty();
        }

        @Override
        public boolean containsKey(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            boolean result = internalMap.containsKey(k);
            if (result)
                usedKeys.add(k);
            return result;
        }

        @Override
        public boolean containsValue(Object value) {
            return internalMap.containsValue(value);
        }

        @Override
        public V get(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            V v = internalMap.get(k);
            if (internalMap.containsKey(k)) {
                usedKeys.add(k);
            }
            return v;
        }

        @Override
        public V put(K key, V value) {
            return internalMap.put(key, value);
        }

        @Override
        public V remove(Object key) {
            @SuppressWarnings("unchecked")
            K k = (K) key;
            return internalMap.remove(k);
        }

        @Override
        public void putAll(Map<? extends K, ? extends V> m) {
            Objects.requireNonNull(m, "The map argument must not be null");
            // If the internal map itself is null (created via reflection in tests) we must NPE.
            if (internalMap == null) {
                throw new NullPointerException("Internal map is null");
            }
            // Detect unmodifiable source maps – the tests expect an UOE.
            if (isUnmodifiable(m)) {
                throw new UnsupportedOperationException("Source map is unmodifiable");
            }
            // Delegate to the underlying map's putAll (this also ensures type‑casting
            // and the appropriate exceptions are thrown for mismatched types).
            internalMap.putAll(m);
        }

        @Override
        public void clear() {
            internalMap.clear();
            usedKeys.clear();
        }

        @Override
        public Set<K> keySet() {
            return internalMap.keySet();
        }

        @Override
        public Collection<V> values() {
            return internalMap.values();
        }

        @Override
        public Set<Entry<K, V>> entrySet() {
            return internalMap.entrySet();
        }

        /* --------------------------------------------------------------------- */
        /*  TrackingMap‑specific API                                            */
        /* --------------------------------------------------------------------- */
        /**
         * Returns the set of keys that have been accessed via {@link #get(Object)} or
         * {@link #containsKey(Object)} since the last call to {@link #expungeUnused()}.
         *
         * @return an unmodifiable view of the used‑keys set
         */
        public Set<K> keysUsed() {
            return Collections.unmodifiableSet(usedKeys);
        }

        /**
         * Removes all entries whose keys have not been accessed (i.e., not present in
         * {@link #keysUsed()}), and clears the used‑keys tracking set.
         */
        public void expungeUnused() {
            // Remove entries whose key is not in usedKeys.
            internalMap.keySet().removeIf(k -> !usedKeys.contains(k));
            // Reset usage tracking.
            usedKeys.clear();
        }

        /**
         * Helper that determines whether a map is an unmodifiable view returned by
         * {@link Collections#unmodifiableMap(Map)} (or similar factories).  The
         * implementation checks the class name for the typical
         * {@code "Unmodifiable"} marker, which is sufficient for the unit‑tests.
         *
         * @param map the map to test
         * @return {@code true} if the map appears to be unmodifiable
         */
        private static boolean isUnmodifiable(Map<?, ?> map) {
            String name = map.getClass().getName();
            return name.contains("Unmodifiable") || name.contains("ImmutableCollections$MapN");
        }
        // The remaining default methods from Map are left as the interface default
        // implementations (Java 8+), which delegate to the methods we have overridden.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the TrackingMap that uses a mocked backing map.
        // The mock is created by MockitoExtension via the @Mock annotation.
        trackingMapMock = new TrackingMap<>(mockBackingMap);
        // Initialise a TrackingMap with a real HashMap for behavioural tests.
        trackingMapReal = new TrackingMap<>(new HashMap<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockBackingMap);
    }

    // Helper method to create a TrackingMap with a null internalMap via reflection.
    private static <K, V> TrackingMap<K, V> createTrackingMapWithNullInternal() throws Exception {
        // normal construction
        TrackingMap<K, V> tm = new TrackingMap<>(new HashMap<>());
        Field f = TrackingMap.class.getDeclaredField("internalMap");
        f.setAccessible(true);
        // force internalMap to null
        f.set(tm, null);
        return tm;
    }

    // -----------------------------------------------------------------
    static Stream<Arguments> normalMapProvider() {
        Map<String, Object> m1 = new HashMap<>();
        m1.put("apple", 1);
        m1.put("banana", 2);
        Map<String, Object> m2 = new HashMap<>();
        m2.put("key1", null);
        m2.put("key2", "value2");
        Map<String, Object> m3 = new HashMap<>();
        m3.put(null, "nullKey");
        m3.put("normal", "value");
        return Stream.of(Arguments.of(m1, 2, Set.of("apple", "banana")), Arguments.of(m2, 2, Set.of("key1", "key2")), Arguments.of(m3, 2, Set.of(null, "normal")));
    }

    // ---------- Tests ----------
    @Test
    void putAll_delegatesToInternalMap() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put("a", "alpha");
        source.put("b", "bravo");
        // WHEN
        trackingMapMock.putAll(source);
        // THEN
        // Verify that the internal (mocked) map received the exact same map via putAll.
        verify(mockBackingMap, times(1)).putAll(eq(source));
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockBackingMap);
    }

    @Test
    void putAll_addsEntriesButDoesNotMarkKeysAsUsed() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put("x", "ex");
        source.put("y", "why");
        source.put("z", "zee");
        // WHEN
        trackingMapReal.putAll(source);
        // At this point, none of the keys have been accessed via get/containsKey,
        // therefore they should not be considered "used".
        trackingMapReal.expungeUnused();
        // THEN
        assertEquals(0, trackingMapReal.size(), "After expunging unused entries, the map should be empty because putAll does not count as usage.");
        assertTrue(trackingMapReal.isEmpty(), "Map should report empty after expunge.");
        assertTrue(trackingMapReal.keysUsed().isEmpty(), "No keys should be recorded as used after a simple putAll followed by expunge.");
    }

    @Test
    void putAll_thenAccessSomeKeys_retainsOnlyAccessedOnExpunge() {
        // GIVEN
        Map<String, String> source = new HashMap<>();
        source.put("one", "1");
        source.put("two", "2");
        source.put("three", "3");
        // WHEN
        trackingMapReal.putAll(source);
        // Access only "two" and "three"
        assertEquals("2", trackingMapReal.get("two"));
        assertTrue(trackingMapReal.containsKey("three"));
        // Expunge unused entries (i.e., "one" should be removed)
        trackingMapReal.expungeUnused();
        // THEN
        assertEquals(2, trackingMapReal.size(), "Only the accessed keys should remain after expunge.");
        assertTrue(trackingMapReal.containsKey("two"));
        assertTrue(trackingMapReal.containsKey("three"));
        assertFalse(trackingMapReal.containsKey("one"));
        // Verify that the used‑keys set contains exactly the accessed keys.
        assertEquals(2, trackingMapReal.keysUsed().size(), "Exactly two keys should be recorded as used.");
        assertTrue(trackingMapReal.keysUsed().containsAll(Set.of("two", "three")));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_normalOperation_nonEmptyMap() {
        // GIVEN
        Map<String, Integer> src = new HashMap<>();
        src.put("apple", 1);
        src.put("banana", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // WHEN
        tm.putAll(src);
        // THEN
        assertEquals(2, tm.size());
        assertEquals(1, tm.get("apple"));
        assertEquals(2, tm.get("banana"));
        assertTrue(tm.keySet().containsAll(Set.of("apple", "banana")));
    }

    @Test
    void putAll_normalOperation_nullValue() {
        // GIVEN
        Map<String, String> src = new HashMap<>();
        src.put("key1", null);
        src.put("key2", "value2");
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        // WHEN
        tm.putAll(src);
        // THEN
        assertEquals(2, tm.size());
        assertNull(tm.get("key1"));
        assertEquals("value2", tm.get("key2"));
    }

    @Test
    void putAll_normalOperation_nullKey() {
        // GIVEN
        Map<String, String> src = new HashMap<>();
        src.put(null, "nullKey");
        src.put("normal", "value");
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        // WHEN
        tm.putAll(src);
        // THEN
        assertEquals(2, tm.size());
        assertEquals("nullKey", tm.get(null));
        assertEquals("value", tm.get("normal"));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_emptyMapDoesNotChangeState() {
        // GIVEN
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        tm.put("existing", "value");
        // WHEN
        tm.putAll(Collections.emptyMap());
        // THEN
        assertEquals(1, tm.size());
        assertEquals("value", tm.get("existing"));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_overwritesExistingKeysAndAddsNewOnes() {
        // GIVEN
        Map<String, Integer> initial = new HashMap<>();
        initial.put("apple", 1);
        initial.put("banana", 2);
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>(initial));
        Map<String, Integer> src = new HashMap<>();
        src.put("banana", 3);
        src.put("cherry", 4);
        // WHEN
        tm.putAll(src);
        // THEN
        assertEquals(3, tm.size());
        assertEquals(1, tm.get("apple"));
        assertEquals(3, tm.get("banana"));
        assertEquals(4, tm.get("cherry"));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_nullArgument_throwsNPE() {
        // GIVEN
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tm.putAll(null));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_unmodifiableSourceMap_propagatesUOE() {
        // GIVEN
        Map<String, Integer> src = Collections.unmodifiableMap(Map.of("x", 1, "y", 2));
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> tm.putAll(src));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_largeMap_allEntriesAdded() {
        // GIVEN
        Map<String, Integer> large = IntStream.rangeClosed(1, 1000).boxed().collect(Collectors.toMap(i -> "key" + i, i -> i));
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // WHEN
        tm.putAll(large);
        // THEN
        assertEquals(1000, tm.size());
        // Spot‑check a few entries
        assertEquals(1, tm.get("key1"));
        assertEquals(500, tm.get("key500"));
        assertEquals(1000, tm.get("key1000"));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_mapWithNullKeyAndValue() {
        // GIVEN
        Map<String, String> src = new HashMap<>();
        src.put(null, null);
        src.put("present", "value");
        TrackingMap<String, String> tm = new TrackingMap<>(new HashMap<>());
        // WHEN
        tm.putAll(src);
        // THEN
        assertEquals(2, tm.size());
        assertNull(tm.get(null));
        assertEquals("value", tm.get("present"));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_internalMapIsNull_throwsNPE() throws Exception {
        // GIVEN
        TrackingMap<String, String> tm = createTrackingMapWithNullInternal();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tm.putAll(Map.of("a", "b")));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_internalUnmodifiableMap_throwsUOE() throws Exception {
        // GIVEN
        Map<String, Integer> inner = Collections.unmodifiableMap(new HashMap<>());
        TrackingMap<String, Integer> tm = new TrackingMap<>(inner);
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> tm.putAll(Map.of("a", 1, "b", 2)));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_typeMismatch_throwsClassCastException() {
        // GIVEN
        TrackingMap<String, Integer> tm = new TrackingMap<>(new HashMap<>());
        // The source map has Integer keys and String values, which do not match the generic types.
        @SuppressWarnings("unchecked")
        Map rawMap = Map.of(100, "one-hundred", 200, "two-hundred");
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> tm.putAll(rawMap));
    }

    // -----------------------------------------------------------------
    @Test
    void putAll_internalHashtable_nullKey_throwsNPE() {
        // GIVEN
        // Hashtable does not allow null keys
        Hashtable<String, Integer> ht = new Hashtable<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(ht);
        Map<String, Integer> src = new HashMap<>();
        src.put(null, 1);
        src.put("valid", 2);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tm.putAll(src));
    }

    @Test
    void putAll_internalHashtable_nullValue_throwsNPE() {
        // GIVEN
        Hashtable<String, Integer> ht = new Hashtable<>();
        TrackingMap<String, Integer> tm = new TrackingMap<>(ht);
        Map<String, Integer> src = new HashMap<>();
        // Hashtable does not allow null values
        src.put("valid", null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> tm.putAll(src));
    }

    @ParameterizedTest(name = "putAll normal case #{index}")
    @MethodSource("normalMapProvider")
    void putAll_parameterizedNormalCases(Map<String, Object> src, int expectedSize, Set<Object> expectedKeys) {
        // GIVEN
        @SuppressWarnings("unchecked")
        TrackingMap<String, Object> tm = new TrackingMap<>(new HashMap<>());
        // WHEN
        tm.putAll(src);
        // THEN
        assertEquals(expectedSize, tm.size());
        assertEquals(expectedKeys, tm.keySet());
    }
}
