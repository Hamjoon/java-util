package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_remove_Test {

    private TestMap<String, String> map;

    private ConcurrentMap<Object, Object> backingMapSpy;

    /**
     * Concrete subclass used only for testing the abstract class.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real ConcurrentHashMap and spy on it so we can verify interactions.
        ConcurrentMap<Object, Object> backingMap = new ConcurrentHashMap<>();
        backingMapSpy = spy(backingMap);
        map = new TestMap<>(backingMapSpy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        map.clear();
    }

    /**
     * Parameter source for the “unnamed” group from the JSON specification.
     *
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the key to pass to {@code remove}</li>
     *   <li>the expected result (either a value, {@code null}, or {@link Class} for an exception)</li>
     *   <li>a description (used only for readability)</li>
     *   <li>a {@link Consumer} that prepares the map’s initial state for the test case</li>
     * </ul>
     */
    private static Stream<Arguments> unnamedCases() {
        return Stream.of(// 1. remove null key
        Arguments.of(null, "valueForNullKey", "Removes a null key. The map contains a null key mapped to \"valueForNullKey\".", (Consumer<TestMap<String, String>>) m -> m.put(null, "valueForNullKey")), // 2. remove missing key
        Arguments.of("missing", null, "Attempts to remove a key that is not present in the map.", (Consumer<TestMap<String, String>>) m -> {
        }), // 3. remove key with null value
        Arguments.of("nullValKey", null, "Removes a key whose associated value is null.", (Consumer<TestMap<String, String>>) m -> m.put("nullValKey", null)), // 4. remove with incompatible key type (expects ClassCastException)
        Arguments.of(// Integer key
        123, ClassCastException.class, "Calls remove with a key of an incompatible type (Integer) when the map is typed for String keys.", (Consumer<TestMap<String, String>>) m -> {
        }), // 5. remove from an empty map (any key)
        Arguments.of("anyKey", null, "Invokes remove on an empty map.", (Consumer<TestMap<String, String>>) m -> {
        }), // 6. remove from a map with two entries, checking size decrement
        Arguments.of("first", "one", "Removes an existing key from a map that initially contains two entries {\"first\"=\"one\", \"second\"=\"two\"}.", (Consumer<TestMap<String, String>>) m -> {
            m.put("first", "one");
            m.put("second", "two");
        }));
    }

    /**
     * Parameter source for the “remove existing key” group (single case from JSON).
     */
    private static Stream<Arguments> existingKeyCases() {
        return Stream.of(Arguments.of("foo", "bar", "Removes an existing non‑null key. The map contains {\"foo\"=\"bar\"}.", (Consumer<TestMap<String, String>>) m -> m.put("foo", "bar")));
    }

    @Test
    void remove_existingNonNullKey_returnsValueAndRemovesEntry() {
        // given
        map.put("key1", "value1");
        // when
        String removed = map.remove("key1");
        // then
        assertEquals("value1", removed, "remove should return the previous value");
        assertFalse(map.containsKey("key1"), "key should no longer be present after removal");
        verify(backingMapSpy, times(1)).remove(any());
    }

    @Test
    void remove_missingKey_returnsNull() {
        // given – map is empty
        // when
        String removed = map.remove("absent");
        // then
        assertNull(removed, "remove of a non‑existent key must return null");
        verify(backingMapSpy, times(1)).remove(any());
    }

    @Test
    void remove_nullKey_returnsAssociatedValue() {
        // given
        map.put(null, "nullKeyValue");
        // when
        String removed = map.remove(null);
        // then
        assertEquals("nullKeyValue", removed, "remove should correctly handle a null key");
        assertFalse(map.containsKey(null), "null key should be removed");
        verify(backingMapSpy, times(1)).remove(any());
    }

    @Test
    void remove_keyWithNullValue_returnsNullButRemovesEntry() {
        // given
        map.put("keyWithNull", null);
        // when
        String removed = map.remove("keyWithNull");
        // then
        assertNull(removed, "remove should return null when the stored value is null");
        assertFalse(map.containsKey("keyWithNull"), "entry should be removed even if its value was null");
        verify(backingMapSpy, times(1)).remove(any());
    }

    @Test
    void remove_multipleCalls_behaveIndependently() {
        // given
        map.put("a", "A");
        map.put(null, "NULL");
        map.put("b", null);
        // when / then
        assertEquals("A", map.remove("a"));
        assertEquals("NULL", map.remove(null));
        assertNull(map.remove("b"));
        assertNull(map.remove("nonexistent"));
        // final state
        assertTrue(map.isEmpty(), "All entries should have been removed");
        verify(backingMapSpy, times(4)).remove(any());
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unnamedCases")
    void remove_unnamedGroup(Object key, Object expected, String description, Consumer<TestMap<String, String>> mapInitializer) {
        // Arrange – set up the map according to the test case
        mapInitializer.accept(map);
        // Act & Assert
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expecting an exception (ClassCastException)
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> map.remove(key), description);
            // In the exception scenario the underlying map's remove should never be invoked.
            verify(backingMapSpy, never()).remove(any());
        } else {
            // Normal removal – capture the returned value
            String actual = map.remove(key);
            assertEquals(expected, actual, description);
            // The key must no longer be present (unless it was never there)
            assertFalse(map.containsKey(key), "Key should be absent after successful removal");
            // Verify that the underlying map's remove method was called exactly once.
            verify(backingMapSpy, times(1)).remove(any());
            // Additional verification for the “first”/“second” case: size must shrink from 2 to 1.
            if ("first".equals(key)) {
                assertEquals(1, map.size(), "After removing one of two entries the map size should be 1");
                assertTrue(map.containsKey("second"), "The other entry should still be present");
            }
        }
        // Reset interactions for the next parameterized iteration.
        reset(backingMapSpy);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("existingKeyCases")
    void remove_existingKeyGroup(Object key, Object expected, String description, Consumer<TestMap<String, String>> mapInitializer) {
        // Arrange
        mapInitializer.accept(map);
        // Act
        String actual = map.remove(key);
        // Assert
        assertEquals(expected, actual, description);
        assertFalse(map.containsKey(key), "Key should be removed after successful call");
        verify(backingMapSpy, times(1)).remove(any());
        // Clean up interaction verification for safety.
        reset(backingMapSpy);
    }
}
