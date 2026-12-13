package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableMap_put_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SealableMap for each test (default underlying map is a mutable HashMap)
        map = new SealableMap<>(sealedSupplier);
        // Populate with a few entries that are useful for several tests
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
        // Ensure the map starts in the un‑sealed state
        sealedState = false;
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the sealed flag so that a failure in one test does not affect another
        sealedState = false;
    }

    /* Helper to inject a custom underlying map via reflection                */
    private static void setUnderlyingMap(SealableMap<?, ?> sealableMap, Map<?, ?> newMap) {
        try {
            Field f = SealableMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(sealableMap, newMap);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Stream<Arguments> provideUnsealedPutCases() {
        // Build expected maps based on the initial population performed in @BeforeEach
        Map<String, Object> base = new LinkedHashMap<>();
        base.put("one", 1);
        base.put("two", 2);
        base.put("three", 3);
        base.put(null, null);
        return // Inserts a new key-value pair
        Stream.// Inserts a new key-value pair
        of(Arguments.of("alpha", 123, "Inserts a new key-value pair into an unsealed map.", null, new LinkedHashMap<>(base) {

            {
                put("alpha", 123);
            }
        }), // Replaces an existing key ("beta" does not exist yet – we first add it to the base)
        Arguments.of("beta", false, "Replaces the value for an existing key in an unsealed map.", "oldValue", new LinkedHashMap<>(base) {

            {
                put("beta", false);
            }
        }), // Null key insertion
        Arguments.of(null, 99, "Inserts a mapping with a null key.", null, new LinkedHashMap<>(base) {

            {
                put(null, 99);
            }
        }), // Null value insertion
        Arguments.of("gamma", null, "Inserts a mapping with a null value.", null, new LinkedHashMap<>(base) {

            {
                put("gamma", null);
            }
        })).map(args -> {
            // Adjust the expected previous value for the "beta" case (already set above)
            String key = (String) args.get()[0];
            Object value = args.get()[1];
            String desc = (String) args.get()[2];
            Object expectedPrev = args.get()[3];
            @SuppressWarnings("unchecked")
            Map<String, Object> expectedMap = (Map<String, Object>) args.get()[4];
            if ("beta".equals(key)) {
                // For the beta case we will insert the old mapping in the test body itself
                expectedPrev = "oldValue";
            }
            return Arguments.of(key, value, desc, expectedPrev, expectedMap);
        });
    }

    private static Stream<Arguments> provideSealedPutCases() {
        return Stream.of(Arguments.of("sealedKey", 999, "Attempt to put a new entry after the map has been sealed."), Arguments.of(null, 123, "Even when the key is null, a sealed map must not allow modifications."));
    }

    @Test
    void testPutWhenUnsealedAddsNewEntry() {
        assertEquals(1, map.get("one"));
        Object previous = map.put("four", 4);
        assertNull(previous, "put should return null when the key is new");
        assertEquals(4, map.get("four"));
        // original 4 entries + the new one => size increased by 1
        assertEquals(1, map.size() - 4);
    }

    @Test
    void testPutWhenUnsealedReplacesExistingEntry() {
        Object previous = map.put("two", 22);
        assertEquals(2, previous, "put should return the previous value for an existing key");
        assertEquals(22, map.get("two"));
    }

    @Test
    void testPutWhenSealedThrowsException() {
        // seal the map
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> map.put("five", 5), "put must throw when the map is sealed");
    }

    @Test
    void testPutNullKey() {
        // Existing map already contains a null key with a null value
        Object previous = map.put(null, 99);
        assertNull(previous, "previous value for a null key should be null (original value was null)");
        assertEquals(99, map.get(null));
    }

    @Test
    void testPutNullValue() {
        Object previous = map.put("ninety‑nine", null);
        assertNull(previous, "previous value for a new key should be null");
        assertNull(map.get("ninety‑nine"));
    }

    @Test
    void testPutReturnsPreviousValueWhenKeyWasPresentAndSealedAfterPut() {
        // Put while unsealed, then seal and verify the map still contains the new value
        map.put("alpha", 10);
        sealedState = true;
        assertEquals(10, map.get("alpha"));
        // Attempting another put while sealed must fail
        assertThrows(UnsupportedOperationException.class, () -> map.put("alpha", 20));
        // The value must remain unchanged
        assertEquals(10, map.get("alpha"));
    }

    @Test
    void testPutDoesNotAffectOtherEntries() {
        map.put("newKey", 123);
        assertEquals(1, map.get("one"));
        assertEquals(2, map.get("two"));
        assertEquals(3, map.get("three"));
        assertNull(map.get(null));
    }

    @Test
    void testPutAndMapEquality() {
        SealableMap<String, Object> another = new SealableMap<>(sealedSupplier);
        another.put("one", 1);
        another.put("two", 2);
        another.put("three", 3);
        another.put(null, null);
        another.put("four", 4);
        map.put("four", 4);
        assertEquals(map, another, "Two SealableMaps with identical contents should be equal");
    }

    /* Parameterized tests for the "put when map is sealed" group               */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideSealedPutCases")
    void testPutWhenSealedThrows(String key, Integer value, String description) {
        // seal the map
        sealedState = true;
        assertThrows(UnsupportedOperationException.class, () -> map.put(key, value), "put must throw UnsupportedOperationException when the map is sealed");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void testPutReplacementWithPreviousNullValue() {
        // Map already contains "delta" -> null (populate via put)
        map.put("delta", null);
        Object previous = map.put("delta", 42);
        assertNull(previous, "Previous value should be null when the old mapping was null");
        assertEquals(42, map.get("delta"));
    }

    @Test
    void testPutIdenticalKeyDifferentInstance() {
        // Insert an entry with key "epsilon"
        map.put("epsilon", 1);
        // Use a new String instance that is equal but not identical
        String newKey = new String("epsilon");
        Object previous = map.put(newKey, 2);
        assertEquals(1, previous, "Previous value should be returned for equal keys");
        assertEquals(2, map.get("epsilon"));
    }

    @Test
    void testPutWhenMapInitiallyEmpty() {
        // Create a fresh map without the @BeforeEach population
        SealableMap<String, Boolean> emptyMap = new SealableMap<>(sealedSupplier);
        assertTrue(emptyMap.isEmpty(), "Map should be empty initially");
        Boolean previous = emptyMap.put("zeta", true);
        assertNull(previous, "Previous value must be null for a new key in an empty map");
        assertTrue(emptyMap.get("zeta"));
        assertEquals(1, emptyMap.size());
    }

    @Test
    void testPutWithBothKeyAndValueNull() {
        SealableMap<Object, Object> mapBothNull = new SealableMap<>(sealedSupplier);
        Object previous = mapBothNull.put(null, null);
        assertNull(previous, "Previous value must be null when putting (null, null) into an empty map");
        assertNull(mapBothNull.get(null));
        assertEquals(1, mapBothNull.size());
    }

    @Test
    void testPutWithSameValueAsExistingMapping() {
        map.put("eta", 42);
        Object previous = map.put("eta", 42);
        assertEquals(42, previous, "put should return the previous value even if the new value is equal");
        assertEquals(42, map.get("eta"));
        // original 4 + eta
        assertEquals(5, map.size());
    }

    /* Tests that require a custom underlying map (unmodifiable, TreeMap, etc.) */
    @Test
    void testPutWhenUnderlyingMapIsUnmodifiable() {
        Map<String, Integer> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        SealableMap<String, Integer> wrapped = new SealableMap<>(sealedSupplier);
        setUnderlyingMap(wrapped, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> wrapped.put("foo", 1), "put must propagate UnsupportedOperationException from the underlying map");
    }

    @Test
    void testPutWithNonComparableKeyOnTreeMap() {
        Map<Object, String> treeMap = new TreeMap<>();
        SealableMap<Object, String> wrapped = new SealableMap<>(sealedSupplier);
        setUnderlyingMap(wrapped, treeMap);
        Object nonComparableKey = new Object();
        assertThrows(ClassCastException.class, () -> wrapped.put(nonComparableKey, "val"), "TreeMap should throw ClassCastException for non‑Comparable keys");
    }

    @Test
    void testPutNullKeyOnTreeMap() {
        Map<String, String> treeMap = new TreeMap<>();
        SealableMap<String, String> wrapped = new SealableMap<>(sealedSupplier);
        setUnderlyingMap(wrapped, treeMap);
        assertThrows(NullPointerException.class, () -> wrapped.put(null, "val"), "TreeMap should throw NullPointerException for null keys");
    }

    @Test
    void testPutNullValueOnConcurrentHashMap() {
        Map<String, Integer> concurrentMap = new ConcurrentHashMap<>();
        SealableMap<String, Integer> wrapped = new SealableMap<>(sealedSupplier);
        setUnderlyingMap(wrapped, concurrentMap);
        assertThrows(NullPointerException.class, () -> wrapped.put("key", null), "ConcurrentHashMap should throw NullPointerException for null values");
    }

    @Test
    void testPutWhenUnderlyingMapThrowsIllegalArgumentException() {
        // Custom map that validates keys and throws IllegalArgumentException for "badKey"
        Map<String, String> validationMap = new AbstractMap<>() {

            private final Map<String, String> delegate = new HashMap<>();

            @Override
            public String put(String k, String v) {
                if ("badKey".equals(k)) {
                    throw new IllegalArgumentException("Invalid key");
                }
                return delegate.put(k, v);
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                return delegate.entrySet();
            }
        };
        SealableMap<String, String> wrapped = new SealableMap<>(sealedSupplier);
        setUnderlyingMap(wrapped, validationMap);
        assertThrows(IllegalArgumentException.class, () -> wrapped.put("badKey", "any"), "Custom validation map should propagate IllegalArgumentException");
    }
}
