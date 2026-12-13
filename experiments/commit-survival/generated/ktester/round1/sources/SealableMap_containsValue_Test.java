package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Supplier;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SealableMap_containsValue_Test {

    private SealableMap<String, Integer> map;

    private volatile boolean sealedState = false;

    private Supplier<Boolean> sealedSupplier = () -> sealedState;

    @Mock
    private Map<String, Integer> mockDelegateMap;

    /**
     * Simple value object with custom {@code equals} / {@code hashCode}.
     * Two instances are considered equal when their {@code id} fields match.
     */
    private static final class CustomKey {

        private final int id;

        CustomKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof CustomKey) && ((CustomKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "CustomKey{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default map used by many tests – contains three entries and a null entry
        map = new SealableMap<>(sealedSupplier);
        map.put("one", 1);
        map.put("two", 2);
        map.put("three", 3);
        map.put(null, null);
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
        sealedState = false;
    }

    private static Stream<Arguments> provideBasicContainsValueCases() {
        return Stream.of(// {"apple"} present
        Arguments.of("apple", true, (Consumer<SealableMap<String, Object>>) m -> m.put("fruit", "apple")), // {"banana"} absent
        Arguments.of("banana", false, (Consumer<SealableMap<String, Object>>) SealableMap_containsValue_Test::emptyMap), // empty map – any lookup false
        Arguments.of("any", false, (Consumer<SealableMap<String, Object>>) SealableMap_containsValue_Test::emptyMap), // null value present
        Arguments.of(null, true, (Consumer<SealableMap<String, Object>>) m -> {
            m.put("k1", null);
        }), // null value absent
        Arguments.of(null, false, (Consumer<SealableMap<String, Object>>) SealableMap_containsValue_Test::emptyMap), // Integer 123 present (mixed types)
        Arguments.of(123, true, (Consumer<SealableMap<String, Object>>) m -> m.put("num", 123)));
    }

    private static void emptyMap(SealableMap<String, Object> m) {
        // intentionally left empty – creates an empty SealableMap
    }

    private static Stream<Arguments> provideAdditionalContainsValueCases() {
        return Stream.of(// Boolean true present
        Arguments.of(true, true, (Consumer<SealableMap<String, Object>>) m -> m.put("bool", true)), // Boolean false absent
        Arguments.of(false, false, (Consumer<SealableMap<String, Object>>) m -> m.put("bool", true)), // CustomKey equality – stored key is not relevant, we test value side.
        // Here we store a CustomKey instance as a *value* to exercise equals().
        Arguments.of(new CustomKey(5), true, (Consumer<SealableMap<String, Object>>) m -> m.put("ck", new CustomKey(5))), Arguments.of(new CustomKey(99), false, (Consumer<SealableMap<String, Object>>) m -> m.put("ck", new CustomKey(5))), // Duplicate values ("dup") under different keys
        Arguments.of("dup", true, (Consumer<SealableMap<String, Object>>) m -> {
            m.put("k1", "dup");
            m.put("k2", "dup");
        }), // Double.NaN stored directly
        Arguments.of(Double.NaN, true, (Consumer<SealableMap<String, Object>>) m -> m.put("nan", Double.NaN)), // New Double(Double.NaN) instance stored
        Arguments.of(Double.NaN, true, (Consumer<SealableMap<String, Object>>) m -> m.put("nanObj", new Double(Double.NaN))), // putAll scenario – source map contains {"k":"zebra"}
        Arguments.of("zebra", true, (Consumer<SealableMap<String, Object>>) m -> {
            Map<String, Object> src = new HashMap<>();
            src.put("k", "zebra");
            m.putAll(src);
        }), // removal scenario – map initially has ("r","removed") then removed
        Arguments.of("removed", false, (Consumer<SealableMap<String, Object>>) m -> {
            m.put("r", "removed");
            m.remove("r");
        }));
    }

    @Test
    void testContainsValuePresentWhenUnsealed() {
        assertTrue(map.containsValue(2), "Map should contain value 2");
        assertTrue(map.containsValue(null), "Map should contain null value");
    }

    @Test
    void testContainsValueAbsentWhenUnsealed() {
        assertFalse(map.containsValue(99), "Map should not contain value 99");
    }

    @Test
    void testContainsValueWhenSealed() {
        // switch to sealed (read‑only) mode
        sealedState = true;
        // containsValue is a read operation, it must still work
        assertTrue(map.containsValue(1), "Sealed map should still report existing value");
        assertFalse(map.containsValue(100), "Sealed map should correctly report missing value");
    }

    @Test
    void testContainsValueDelegatesToUnderlyingMap() {
        // Arrange: mock delegate returns true for value 42
        when(mockDelegateMap.containsValue(42)).thenReturn(true);
        when(mockDelegateMap.containsValue(99)).thenReturn(false);
        // Create a SealableMap that wraps the mocked map
        SealableMap<String, Integer> delegatedMap = new SealableMap<>(mockDelegateMap, sealedSupplier);
        // Act & Assert
        assertTrue(delegatedMap.containsValue(42), "Delegated map should return true for 42");
        assertFalse(delegatedMap.containsValue(99), "Delegated map should return false for 99");
        // Verify that the underlying map's containsValue was invoked exactly once per call
        verify(mockDelegateMap, times(1)).containsValue(42);
        verify(mockDelegateMap, times(1)).containsValue(99);
    }

    @Test
    void testContainsValueWithNullKeyAndValueWhenSealed() {
        sealedState = true;
        // The map contains a null key mapped to a null value; containsValue(null) must be true
        assertTrue(map.containsValue(null), "Sealed map should report presence of null value");
    }

    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("provideBasicContainsValueCases")
    void testBasicContainsValue(Object value, boolean expected, Consumer<SealableMap<String, Object>> configurator) {
        // Build a fresh map for each case to avoid cross‑test contamination
        SealableMap<String, Object> testMap = new SealableMap<>(sealedSupplier);
        configurator.accept(testMap);
        assertEquals(expected, testMap.containsValue(value), () -> "containsValue(" + value + ") should be " + expected);
    }

    @ParameterizedTest(name = "{index} => value={0}, expected={1}")
    @MethodSource("provideAdditionalContainsValueCases")
    void testAdditionalContainsValue(Object value, boolean expected, Consumer<SealableMap<String, Object>> configurator) {
        SealableMap<String, Object> testMap = new SealableMap<>(sealedSupplier);
        configurator.accept(testMap);
        assertEquals(expected, testMap.containsValue(value), () -> "containsValue(" + value + ") should be " + expected);
    }

    @Test
    void testContainsValueThrowsWhenUnderlyingMapIsNull() throws Exception {
        // Create a normal SealableMap and then nullify its private 'map' field via reflection
        SealableMap<String, Object> vulnerableMap = new SealableMap<>(sealedSupplier);
        // ensure map was instantiated
        vulnerableMap.put("a", "a");
        // Use reflection to set the private field 'map' to null
        Field mapField = SealableMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(vulnerableMap, null);
        // Expect a NullPointerException when invoking containsValue
        assertThrows(NullPointerException.class, () -> vulnerableMap.containsValue("any"), "Calling containsValue on a SealableMap with a null delegate should throw NPE");
    }
}
