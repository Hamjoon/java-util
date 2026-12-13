package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AbstractConcurrentNullSafeMap#putIfAbsent(Object, Object)}.
 *
 * <p>
 * The test class uses a concrete anonymous subclass that implements the
 * {@code mask* / unmask*} methods as simple identity transformations with a
 * sentinel string for {@code null} values. This isolates the behaviour of
 * {@code putIfAbsent} from the actual sentinel implementation used in the
 * library.
 * </p>
 */
@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_putIfAbsent_Test {

    /** Sentinel used to represent a {@code null} key/value inside the map. */
    private static final String NULL_SENTINEL = "<<NULL>>";

    /** Mocked internal map that stores the actual data. */
    @Mock
    private ConcurrentMap<Object, Object> internalMap;

    /** Instance of a concrete subclass of the abstract class under test. */
    private AbstractConcurrentNullSafeMap<String, String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete subclass that simply substitutes null with a sentinel.
        map = new AbstractConcurrentNullSafeMap<String, String>(internalMap) {
            @Override
            protected Object maskNullKey(String key) {
                return key == null ? NULL_SENTINEL : key;
            }

            @Override
            protected Object maskNullValue(String value) {
                return value == null ? NULL_SENTINEL : value;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullKey(Object key) {
                return NULL_SENTINEL.equals(key) ? null : (String) key;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullValue(Object value) {
                return NULL_SENTINEL.equals(value) ? null : (String) value;
            }
        };
    }

    /* --------------------------------------------------------------------- */
    /*  1. Behaviour with various key/value nullability (parameterized)      */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("providePutIfAbsentScenarios")
    void putIfAbsent_VariousNullability(String key, String value, String expected, String description) {
        // Mask the parameters using the same logic as the map implementation.
        Object maskedKey = map.maskNullKey(key);
        Object maskedValue = map.maskNullValue(value);
        Object maskedPrev = expected == null ? null : expected;

        // Mock the internal map to return the expected previous value.
        when(internalMap.putIfAbsent(maskedKey, maskedValue)).thenReturn(maskedPrev);

        // Execute the method under test.
        String result = map.putIfAbsent(key, value);

        // Verify the returned value (unmasked) matches expectation.
        assertEquals(expected, result, description);
        verify(internalMap, times(1)).putIfAbsent(maskedKey, maskedValue);
    }

    private static Stream<Arguments> providePutIfAbsentScenarios() {
        return Stream.of(
                // key not present, both non‑null
                Arguments.of("alpha", "first", null,
                        "Key 'alpha' is not present and both key/value are non‑null. Should return null."),
                // key already present, return existing value
                Arguments.of("alpha", "second", "first",
                        "Key 'alpha' already exists with value 'first'. Should return the existing value."),
                // null key, non‑null value, absent
                Arguments.of(null, "nullKeyValue", null,
                        "Null key with non‑null value, entry absent, should return null."),
                // non‑null key, null value, absent
                Arguments.of("beta", null, null,
                        "Non‑null key with null value, entry absent, should return null."),
                // both null, absent
                Arguments.of(null, null, null,
                        "Both key and value are null, entry absent, should return null."),
                // insert new entry for next case (no return value)
                Arguments.of("gamma", "initial", null,
                        "Insert a new entry with key 'gamma' and non‑null value."),
                // existing key with non‑null value, putIfAbsent with null value
                Arguments.of("gamma", null, "initial",
                        "Key 'gamma' exists, putIfAbsent with null value must return existing value."),
                // insert null key with non‑null value for next case
                Arguments.of(null, "existingNullKeyValue", null,
                        "Insert entry with null key and non‑null value."),
                // null key already present, putIfAbsent with null value
                Arguments.of(null, null, "existingNullKeyValue",
                        "Null key already present, putIfAbsent with null value returns existing value.")
        );
    }

    /* --------------------------------------------------------------------- */
    /*  2. Existing value is null (parameterized)                            */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideExistingNullValueScenarios")
    void putIfAbsent_ExistingNullValue(String key, String value, String description) {
        // Both key and/or value may be null – the sentinel represents a stored null.
        Object maskedKey = map.maskNullKey(key);
        Object maskedValue = map.maskNullValue(value);
        // The internal map already contains a null value, represented by the sentinel.
        when(internalMap.putIfAbsent(maskedKey, maskedValue)).thenReturn(NULL_SENTINEL);

        String result = map.putIfAbsent(key, value);

        assertNull(result, description);
        verify(internalMap, times(1)).putIfAbsent(maskedKey, maskedValue);
    }

    private static Stream<Arguments> provideExistingNullValueScenarios() {
        return Stream.of(
                Arguments.of("delta", "newVal",
                        "Pre‑condition: key 'delta' maps to null. putIfAbsent should return null."),
                Arguments.of("delta", null,
                        "Pre‑condition: key 'delta' maps to null. putIfAbsent with null value returns null."),
                Arguments.of(null, "newNullKeyValue",
                        "Pre‑condition: null key maps to null. putIfAbsent should return null."),
                Arguments.of(null, null,
                        "Pre‑condition: null key maps to null. putIfAbsent(null,null) returns null.")
        );
    }

    /* --------------------------------------------------------------------- */
    /*  3. Size invariance – uses a real ConcurrentHashMap (no mock)          */
    /* --------------------------------------------------------------------- */

    @Test
    void putIfAbsent_SizeInvariance() {
        // Use a real concurrent map so we can observe size changes.
        ConcurrentMap<Object, Object> realMap = new ConcurrentHashMap<>();
        AbstractConcurrentNullSafeMap<String, String> realNullSafeMap = new AbstractConcurrentNullSafeMap<String, String>(realMap) {
            @Override
            protected Object maskNullKey(String key) {
                return key == null ? NULL_SENTINEL : key;
            }

            @Override
            protected Object maskNullValue(String value) {
                return value == null ? NULL_SENTINEL : value;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullKey(Object key) {
                return NULL_SENTINEL.equals(key) ? null : (String) key;
            }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullValue(Object value) {
                return NULL_SENTINEL.equals(value) ? null : (String) value;
            }
        };

        // 1st insertion – map was empty.
        assertEquals(0, realNullSafeMap.size(), "Map should start empty");
        assertNull(realNullSafeMap.putIfAbsent("epsilon", "v1"));
        assertEquals(1, realNullSafeMap.size(), "After first putIfAbsent the size must be 1");

        // Attempt to insert a second value for the same key – size must stay 1.
        assertEquals("v1", realNullSafeMap.putIfAbsent("epsilon", "v2"));
        assertEquals(1, realNullSafeMap.size(), "Size must remain 1 when key already present");

        // Null key insertion – size becomes 2.
        assertNull(realNullSafeMap.putIfAbsent(null, "nullVal1"));
        assertEquals(2, realNullSafeMap.size(), "After inserting null key size must be 2");

        // Second insertion for null key – size stays 2.
        assertEquals("nullVal1", realNullSafeMap.putIfAbsent(null, "nullVal2"));
        assertEquals(2, realNullSafeMap.size(), "Size must stay 2 when null key already present");
    }

    /* --------------------------------------------------------------------- */
    /*  4. Exception – null internal map                                      */
    /* --------------------------------------------------------------------- */

    @Test
    void putIfAbsent_NullInternalMap_ThrowsNPE() {
        // Subclass that forwards a null internal map to the super‑constructor.
        AbstractConcurrentNullSafeMap<String, String> mapWithNullDelegate = new AbstractConcurrentNullSafeMap<String, String>(null) {
            @Override
            protected Object maskNullKey(String key) { return key; }

            @Override
            protected Object maskNullValue(String value) { return value; }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullKey(Object key) { return (String) key; }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullValue(Object value) { return (String) value; }
        };

        assertThrows(NullPointerException.class,
                () -> mapWithNullDelegate.putIfAbsent("anyKey", "anyValue"),
                "Calling putIfAbsent when internalMap is null must throw NPE");
    }

    /* --------------------------------------------------------------------- */
    /*  5. Exception – type incompatibility (ClassCastException)             */
    /* --------------------------------------------------------------------- */

    @Test
    void putIfAbsent_NonStringKey_ThrowsClassCastException() {
        // Real map with generic types <String,String> but referenced as <Object,Object>.
        ConcurrentMap<Object, Object> typedMap = new ConcurrentHashMap<>();
        AbstractConcurrentNullSafeMap<String, String> mapUnderTest = new AbstractConcurrentNullSafeMap<String, String>(typedMap) {
            @Override
            protected Object maskNullKey(String key) { return key; }

            @Override
            protected Object maskNullValue(String value) { return value; }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullKey(Object key) { return (String) key; }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullValue(Object value) { return (String) value; }
        };

        // The key is an Integer, which is incompatible with the map's declared type.
        assertThrows(ClassCastException.class,
                () -> mapUnderTest.putIfAbsent((String) (Object) Integer.valueOf(123), "stringValue"),
                "Using a non‑String key should cause ClassCastException");
    }

    @Test
    void putIfAbsent_NonStringValue_ThrowsClassCastException() {
        // Real map with generic types <String,String>.
        ConcurrentMap<Object, Object> typedMap = new ConcurrentHashMap<>();
        AbstractConcurrentNullSafeMap<String, String> mapUnderTest = new AbstractConcurrentNullSafeMap<String, String>(typedMap) {
            @Override
            protected Object maskNullKey(String key) { return key; }

            @Override
            protected Object maskNullValue(String value) { return value; }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullKey(Object key) { return (String) key; }

            @Override
            @SuppressWarnings("unchecked")
            protected String unmaskNullValue(Object value) { return (String) value; }
        };

        // The value is an Integer, which is incompatible with the map's declared type.
        assertThrows(ClassCastException.class,
                () -> mapUnderTest.putIfAbsent("validKey", (String) (Object) Integer.valueOf(456)),
                "Using a non‑String value should cause ClassCastException");
    }

    /* --------------------------------------------------------------------- */
    /*  6. Exception – unsupported operation (propagation)                    */
    /* --------------------------------------------------------------------- */

    @Test
    void putIfAbsent_InternalMapThrowsUnsupportedOperationException() {
        // Configure the mock to throw on putIfAbsent.
        when(internalMap.putIfAbsent(any(), any())).thenThrow(new UnsupportedOperationException("read‑only"));

        assertThrows(UnsupportedOperationException.class,
                () -> map.putIfAbsent("key", "value"),
                "UnsupportedOperationException from the delegate must be propagated");
    }

    /* --------------------------------------------------------------------- */
    /*  Existing explicit tests (kept for completeness)                      */
    /* --------------------------------------------------------------------- */

    @Test
    void putIfAbsent_KeyAndValueAbsent_ReturnsNull() {
        // GIVEN
        String key = "alpha";
        String value = "beta";

        when(internalMap.putIfAbsent(key, value)).thenReturn(null);

        // WHEN
        String result = map.putIfAbsent(key, value);

        // THEN
        assertNull(result, "When the key is absent, putIfAbsent should return null");
        verify(internalMap, times(1)).putIfAbsent(key, value);
    }

    @Test
    void putIfAbsent_NullKeyAndNullValue_ReturnsNull() {
        // GIVEN
        String masked = NULL_SENTINEL; // both key and value become the sentinel

        when(internalMap.putIfAbsent(masked, masked)).thenReturn(null);

        // WHEN
        String result = map.putIfAbsent(null, null);

        // THEN
        assertNull(result, "When both key and value are null, the method should return null");
        verify(internalMap, times(1)).putIfAbsent(masked, masked);
    }

    @Test
    void putIfAbsent_KeyAlreadyPresent_ReturnsExistingValue() {
        // GIVEN
        String key = "gamma";
        String newValue = "new";
        String existingMasked = "existing";

        when(internalMap.putIfAbsent(key, newValue)).thenReturn(existingMasked);

        // WHEN
        String result = map.putIfAbsent(key, newValue);

        // THEN
        assertEquals(existingMasked, result,
                "When the key already exists, putIfAbsent must return the existing value");
        verify(internalMap, times(1)).putIfAbsent(key, newValue);
    }

    @Test
    void putIfAbsent_KeyAlreadyPresent_WithNullExistingValue_ReturnsNull() {
        // GIVEN
        String key = "delta";
        String newValue = "new";

        when(internalMap.putIfAbsent(key, newValue)).thenReturn(NULL_SENTINEL);

        // WHEN
        String result = map.putIfAbsent(key, newValue);

        // THEN
        assertNull(result, "If the existing value is null (sentinel), the method should return null");
        verify(internalMap, times(1)).putIfAbsent(key, newValue);
    }
}