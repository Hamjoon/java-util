package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_containsValue_Test {

    /**
     * Mocked backing map – used to verify delegation.
     */
    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    /**
     * Instance under test.
     */
    private TestMap mapUnderTest;

    /**
     * Concrete implementation used only for testing.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito injects the mock; we wrap it in the concrete TestMap.
        mapUnderTest = new TestMap(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep each test independent.
        reset(mockInternalMap);
    }

    /**
     * Parameter source for null‑value scenarios.
     */
    private static Stream<Arguments> nullValueProvider() {
        return Stream.of(// map contains a null value (stored as sentinel)
        arguments(null, List.of(entry("a", "Alpha"), entry(null, null)), true, "null value present"), // map does NOT contain a null value
        arguments(null, List.of(entry("x", "Xray"), entry("y", "Yankee")), false, "null value absent"), // empty map
        arguments(null, Collections.emptyList(), false, "empty map"));
    }

    /**
     * Parameter source for non‑null‑value scenarios.
     */
    private static Stream<Arguments> nonNullValueProvider() {
        return Stream.of(// value present
        arguments("Bravo", List.of(entry("b", "Bravo"), entry("c", "Charlie")), true, "value present"), // value absent
        arguments("Delta", List.of(entry("e", "Echo"), entry("f", "Foxtrot")), false, "value absent"), // duplicate values
        arguments("Gamma", List.of(entry("g1", "Gamma"), entry("g2", "Gamma")), true, "duplicate values"), // null key with matching non‑null value
        arguments("NonNull", List.of(entry(null, "NonNull")), true, "null key, matching value"), // null key with non‑matching value
        arguments("Missing", List.of(entry(null, "Present")), false, "null key, non‑matching value"), // empty map (non‑null search)
        arguments("Anything", Collections.emptyList(), false, "empty map, non‑null"));
    }

    /**
     * Helper to create map entries for the parameter sources.
     */
    private static Map.Entry<String, String> entry(String key, String value) {
        return new AbstractMap.SimpleEntry<>(key, value);
    }

    /**
     * Helper that uses reflection to set the protected final {@code internalMap} field to {@code null}.
     */
    private static void setInternalMapToNull(AbstractConcurrentNullSafeMap<?, ?> target) throws Exception {
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(target, null);
    }

    /**
     * When the argument is {@code null}, {@code containsValue} must look for the
     * {@code NULL_VALUE} sentinel in the internal map.
     */
    @Test
    void containsValue_nullValue_delegatesToSentinel() {
        // Arrange
        when(mockInternalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenReturn(true);
        // Act
        boolean result = mapUnderTest.containsValue(null);
        // Assert
        assertTrue(result, "containsValue(null) should return true when sentinel is present");
        verify(mockInternalMap, times(1)).containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * When the argument is non‑null, the method must forward the exact value to the
     * internal map.
     */
    @Test
    void containsValue_nonNullValue_delegatesDirectly() {
        // Arrange
        String search = "someValue";
        when(mockInternalMap.containsValue(search)).thenReturn(false);
        // Act
        boolean result = mapUnderTest.containsValue(search);
        // Assert
        assertFalse(result, "containsValue(non‑null) should reflect the internal map's result");
        verify(mockInternalMap, times(1)).containsValue(search);
        verifyNoMoreInteractions(mockInternalMap);
    }

    /**
     * Integration‑style test using a real {@link ConcurrentHashMap} as the backing map.
     * Confirms that null handling works end‑to‑end without mocks.
     */
    @Test
    void containsValue_integrationWithRealMap() {
        // Use a real map instead of the mock.
        ConcurrentMap<Object, Object> realBacking = new ConcurrentHashMap<>();
        TestMap realMap = new TestMap(realBacking);
        // Populate the map with a null key and a null value.
        realMap.put(null, "valueForNullKey");
        realMap.put("keyForNullValue", null);
        // The map should report that it contains the null value.
        assertTrue(realMap.containsValue(null), "containsValue(null) should be true when a null value is stored");
        // And it should correctly report a non‑null value.
        assertTrue(realMap.containsValue("valueForNullKey"), "containsValue(non‑null) should be true for an existing entry");
        // A value that does not exist must return false.
        assertFalse(realMap.containsValue("absent"), "containsValue(non‑null) should be false for a missing entry");
    }

    /**
     * Integration test for {@code containsValue(null)} using a real backing map.
     * The map is populated according to the supplied {@code mapEntries}.
     */
    @ParameterizedTest(name = "containsValue(null) → {3}")
    @MethodSource("nullValueProvider")
    void containsValue_nullArgument_integration(Object ignored, List<Map.Entry<String, String>> mapEntries, boolean expected, String description) {
        // Use a real ConcurrentHashMap as backing store.
        ConcurrentMap<Object, Object> realBacking = new ConcurrentHashMap<>();
        TestMap realMap = new TestMap(realBacking);
        // Populate the map via the public API (handles null masking automatically).
        for (Map.Entry<String, String> e : mapEntries) {
            realMap.put(e.getKey(), e.getValue());
        }
        boolean result = realMap.containsValue(null);
        assertEquals(expected, result, () -> "containsValue(null) should be " + expected + " when " + description);
    }

    /**
     * Integration test for {@code containsValue(non‑null)} using a real backing map.
     */
    @ParameterizedTest(name = "containsValue({0}) → {3}")
    @MethodSource("nonNullValueProvider")
    void containsValue_nonNullArgument_integration(String searchValue, List<Map.Entry<String, String>> mapEntries, boolean expected, String description) {
        ConcurrentMap<Object, Object> realBacking = new ConcurrentHashMap<>();
        TestMap realMap = new TestMap(realBacking);
        for (Map.Entry<String, String> e : mapEntries) {
            realMap.put(e.getKey(), e.getValue());
        }
        boolean result = realMap.containsValue(searchValue);
        assertEquals(expected, result, () -> "containsValue(" + searchValue + ") should be " + expected + " when " + description);
    }

    @Test
    void containsValue_sentinelString_notPresent() {
        // Store regular values, none equal to the enum constant string.
        mapUnderTest.put("s1", "someValue");
        mapUnderTest.put("s2", "anotherValue");
        assertFalse(mapUnderTest.containsValue("NullSentinel.NULL_VALUE"), "String literal \"NullSentinel.NULL_VALUE\" should not match the sentinel enum");
    }

    @Test
    void containsValue_sentinelEnumStoredAsValue() {
        // Directly store the enum constant as a value via the internal map.
        mapUnderTest.internalMap.put("s", AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE);
        assertTrue(mapUnderTest.containsValue("NullSentinel.NULL_VALUE") == false, "String literal should still be false");
        // Now query using the actual enum constant – it should be found.
        assertTrue(mapUnderTest.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE), "When the enum constant is stored as a value, containsValue should return true");
    }

    @Test
    void containsValue_internalMapNull_throwsNPE_forNullArgument() throws Exception {
        // Set the protected final field to null via reflection.
        setInternalMapToNull(mapUnderTest);
        assertThrows(NullPointerException.class, () -> mapUnderTest.containsValue(null), "Calling containsValue(null) with internalMap == null should throw NPE");
    }

    @Test
    void containsValue_internalMapNull_throwsNPE_forNonNullArgument() throws Exception {
        setInternalMapToNull(mapUnderTest);
        assertThrows(NullPointerException.class, () -> mapUnderTest.containsValue("any"), "Calling containsValue(non‑null) with internalMap == null should throw NPE");
    }

    @Test
    void containsValue_internalMapThrowsException_forNullArgument() {
        when(mockInternalMap.containsValue(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mapUnderTest.containsValue(null), "Exception from internalMap should propagate");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void containsValue_internalMapThrowsException_forNonNullArgument() {
        String search = "someValue";
        when(mockInternalMap.containsValue(search)).thenThrow(new IllegalStateException("boom"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mapUnderTest.containsValue(search), "Exception from internalMap should propagate");
        assertEquals("boom", ex.getMessage());
    }
}
