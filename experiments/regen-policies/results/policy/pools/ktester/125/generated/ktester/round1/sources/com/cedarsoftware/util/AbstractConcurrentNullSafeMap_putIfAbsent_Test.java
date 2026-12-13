package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_putIfAbsent_Test {

    private AbstractConcurrentNullSafeMap<String, String> map;

    /**
     * Concrete implementation used for most tests – delegates to a {@link ConcurrentHashMap}.
     */
    private static class TestConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestConcurrentNullSafeMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Allows injection of a custom {@link ConcurrentMap} (e.g., a mock).
     */
    private static class CustomConcurrentNullSafeMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        CustomConcurrentNullSafeMap(ConcurrentMap<Object, Object> custom) {
            super(custom);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for each test to guarantee isolation.
        map = new TestConcurrentNullSafeMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        map = null;
    }

    /**
     * Provides the arguments for {@link #putIfAbsent_StringScenarios}.
     */
    private static Stream<Arguments> basicStringScenarios() {
        // 1) key absent, value stored, returns null
        // 2) key present, returns existing value, does not overwrite
        // 3) null value stored for a new key
        // 4) key already maps to null, second putIfAbsent returns null (previous value)
        // 5) null key with non‑null value
        // 6) both key and value null
        // 7) key absent with null value (different key from case 3)
        // 8) same key now maps to null, putIfAbsent with non‑null returns null (previous)
        return Stream.of(arguments("alpha", "first", null, "Key 'alpha' is not present – should store 'first' and return null.", null), arguments("alpha", "second", "first", "Key 'alpha' already maps to 'first' – should return 'first' and not replace.", Map.of("alpha", "first")), arguments("beta", null, null, "Key 'beta' absent, null value – should store null and return null.", null), arguments("beta", "new", null, "Key 'beta' already maps to null – should return null and keep null mapping.", Map.of("beta", null)), arguments(null, "nullKeyValue", null, "Null key absent – should store value and return null.", null), arguments(null, null, null, "Both key and value null – should store null value for null key and return null.", null), arguments("gamma", null, null, "Key 'gamma' absent, null value – should store null and return null.", null), arguments("gamma", "another", null, "Key 'gamma' already maps to null – should return null and keep null mapping.", Map.of("gamma", null)));
    }

    private static Stream<Arguments> existingNonNullScenarios() {
        return Stream.of(arguments("alpha", null, "first", "Key 'alpha' maps to 'first'; putIfAbsent with null must return 'first' and not replace."), arguments("alpha", "first", "first", "Key 'alpha' maps to 'first'; putIfAbsent with same value must return 'first'."), arguments("alpha", "second", "first", "Key 'alpha' maps to 'first'; putIfAbsent with different value must return 'first'."));
    }

    private static Stream<Arguments> nullKeyExistingScenarios() {
        return Stream.of(arguments(null, null, "nullKeyValue", "Null key already maps to non‑null; putIfAbsent with null must return existing value."), arguments(null, "newValue", null, "Null key already maps to null; putIfAbsent with non‑null must return null (previous)."));
    }

    @Test
    void putIfAbsentAddsWhenKeyIsAbsent() {
        // given
        String key = "key1";
        String value = "value1";
        // when
        String previous = map.putIfAbsent(key, value);
        // then
        assertNull(previous, "Previous value should be null when the key was absent");
        assertEquals(value, map.get(key), "The value should be stored for the new key");
    }

    @Test
    void putIfAbsentReturnsExistingWhenKeyIsPresent() {
        // given
        String key = "key2";
        String firstValue = "first";
        String secondValue = "second";
        // pre‑populate
        map.put(key, firstValue);
        // when
        String previous = map.putIfAbsent(key, secondValue);
        // then
        assertEquals(firstValue, previous, "Should return the existing value");
        assertEquals(firstValue, map.get(key), "Existing value must not be overwritten");
    }

    @Test
    void putIfAbsentHandlesNullKey() {
        // given
        String value = "nullKeyValue";
        // when
        String previous = map.putIfAbsent(null, value);
        // then
        assertNull(previous, "Previous value should be null for a new null key");
        assertEquals(value, map.get(null), "Value associated with null key should be stored");
    }

    @Test
    void putIfAbsentHandlesNullValue() {
        // given
        String key = "nullValueKey";
        // when
        String previous = map.putIfAbsent(key, null);
        // then
        assertNull(previous, "Previous value should be null for a new key");
        assertNull(map.get(key), "Stored value should be null");
    }

    @Test
    void putIfAbsentHandlesBothNullKeyAndNullValue() {
        // when
        String previous = map.putIfAbsent(null, null);
        // then
        assertNull(previous, "Previous value should be null for new null key/value pair");
        assertNull(map.get(null), "Retrieving the null key should yield null value");
    }

    /* --------------------------------------------------------------
     *  Basic putIfAbsent scenarios (String keys/values)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("basicStringScenarios")
    void putIfAbsent_StringScenarios(String key, String value, String expectedPrev, String description, Map<String, String> prepopulate) {
        // Arrange – pre‑populate the map if the scenario requires an existing entry.
        if (prepopulate != null) {
            prepopulate.forEach(map::put);
        }
        // Act
        String previous = map.putIfAbsent(key, value);
        // Assert
        assertEquals(expectedPrev, previous, description);
        assertEquals(value, map.get(key), "After putIfAbsent the map must contain the supplied value for the key");
    }

    /* --------------------------------------------------------------
     *  Scenarios where the key already has a non‑null value (String)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("existingNonNullScenarios")
    void putIfAbsent_ExistingNonNull(String key, String value, String expectedPrev, String description) {
        // Arrange – map already contains key -> "first"
        map.put(key, "first");
        // Act
        String previous = map.putIfAbsent(key, value);
        // Assert
        assertEquals(expectedPrev, previous, description);
        assertEquals("first", map.get(key), "Existing non‑null value must remain unchanged");
    }

    /* --------------------------------------------------------------
     *  Scenarios with an existing null key mapping
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nullKeyExistingScenarios")
    void putIfAbsent_NullKeyExisting(Object key, Object value, Object expectedPrev, String description) {
        // Arrange – map already contains null key -> "nullKeyValue"
        map.put(null, "nullKeyValue");
        // Act
        Object previous = map.putIfAbsent((String) key, (String) value);
        // Assert
        assertEquals(expectedPrev, previous, description);
        assertEquals("nullKeyValue", map.get(null), "Existing null‑key mapping must stay unchanged");
    }

    /* --------------------------------------------------------------
     *  Type‑variation tests (Integer keys/values)
     * -------------------------------------------------------------- */
    @Test
    void putIfAbsent_TypeVariations_IntegerKeyAndValue() {
        // Use a map with Integer types
        AbstractConcurrentNullSafeMap<Integer, Integer> intMap = new TestConcurrentNullSafeMap<>();
        // 1) absent key
        Integer prev1 = intMap.putIfAbsent(42, 100);
        assertNull(prev1, "First insertion should return null");
        assertEquals(100, intMap.get(42));
        // 2) same key with different value
        Integer prev2 = intMap.putIfAbsent(42, 200);
        assertEquals(100, prev2, "Second insertion should return the existing value 100");
        assertEquals(100, intMap.get(42), "Value must remain 100");
    }

    /* --------------------------------------------------------------
     *  Size‑unchanged verification
     * -------------------------------------------------------------- */
    @Test
    void putIfAbsent_SizeUnchangedWhenKeyExists() {
        // Pre‑populate with two entries
        map.put("alpha", "first");
        map.put(null, "nullKeyValue");
        int originalSize = map.size();
        // Attempt to putIfAbsent with existing keys
        String prevAlpha = map.putIfAbsent("alpha", "third");
        String prevNull = map.putIfAbsent(null, "anotherNullKeyValue");
        assertEquals("first", prevAlpha);
        assertEquals("nullKeyValue", prevNull);
        assertEquals(originalSize, map.size(), "Map size must stay unchanged when key already present");
    }

    /* --------------------------------------------------------------
     *  Exception propagation – internalMap is null
     * -------------------------------------------------------------- */
    @Test
    void putIfAbsent_ThrowsWhenInternalMapIsNull() throws Exception {
        // Use reflection to nullify the internal map
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(map, null);
        // Expect a NullPointerException when delegating to the null internal map
        assertThrows(NullPointerException.class, () -> map.putIfAbsent("anyKey", "anyValue"), "Calling putIfAbsent with a null internalMap should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Exception propagation – underlying map throws custom exception
     * -------------------------------------------------------------- */
    @Test
    void putIfAbsent_PropagatesExceptionFromUnderlyingMap() {
        // Mock a ConcurrentMap that always throws IllegalStateException on putIfAbsent
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> mockMap = Mockito.mock(ConcurrentMap.class);
        Mockito.when(mockMap.putIfAbsent(Mockito.any(), Mockito.any())).thenThrow(new IllegalStateException("forced failure"));
        // Inject the mock into a custom concrete subclass
        AbstractConcurrentNullSafeMap<String, String> customMap = new CustomConcurrentNullSafeMap<>(mockMap);
        // Verify that the exception propagates unchanged
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> customMap.putIfAbsent("testKey", "testValue"), "Exception from underlying map must be propagated");
        assertEquals("forced failure", ex.getMessage());
    }
}
