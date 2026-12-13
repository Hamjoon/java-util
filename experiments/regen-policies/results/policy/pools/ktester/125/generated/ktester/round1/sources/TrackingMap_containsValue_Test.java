package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TrackingMap_containsValue_Test {

    /**
     * The map that backs the {@link TrackingMap} under test.
     */
    private Map<String, Object> backingMap;

    /**
     * The {@link TrackingMap} instance used in each test.
     */
    private TrackingMap<String, Object> trackingMap;

    /**
     * Simple custom object with value‑based {@code equals} / {@code hashCode}.
     */
    private static final class CustomKey {

        private final String data;

        CustomKey(String data) {
            this.data = data;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomKey))
                return false;
            CustomKey that = (CustomKey) o;
            return Objects.equals(data, that.data);
        }

        @Override
        public int hashCode() {
            return Objects.hash(data);
        }

        @Override
        public String toString() {
            return "CustomKey{" + data + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a plain HashMap as the underlying map – the behaviour of
        // containsValue does not depend on any special map implementation.
        backingMap = new HashMap<>();
        trackingMap = new TrackingMap<>(backingMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and guard against accidental cross‑test state leakage.
        trackingMap = null;
        backingMap = null;
    }

    /**
     * Supplies a stream of arguments for the basic {@code containsValue} scenarios.
     * Each element is an {@code Object[]} with three entries:
     * <ol>
     *   <li>the value to query</li>
     *   <li>the expected boolean result</li>
     *   <li>a description used only for readability</li>
     * </ol>
     */
    private static Stream<Object[]> basicValueProvider() {
        return Stream.of(new Object[] { "apple", true, "Map contains value \"apple\"" }, new Object[] { "banana", false, "Map does not contain value \"banana\"" }, new Object[] { null, true, "Map contains a null value" }, new Object[] { null, false, "Empty map – no null values" }, new Object[] { "duplicate", true, "Multiple keys map to the same value \"duplicate\"" }, new Object[] { "mixedCase", false, "Case‑sensitive check – stored \"MixedCase\"" });
    }

    /**
     * Supplies arguments for the additional value‑type scenarios.
     */
    private static Stream<Object[]> additionalValueProvider() {
        return Stream.of(new Object[] { 42, true, "Integer value present" }, new Object[] { 99, false, "Integer value absent" }, new Object[] { Double.NaN, true, "Double.NaN present" }, new Object[] { Arrays.asList(1, 2), true, "Equal List instance" }, new Object[] { Arrays.asList(2, 1), false, "Different order List" }, new Object[] { null, true, "Two null values present" }, new Object[] { null, false, "No null values in non‑empty map" }, new Object[] { new CustomKey("abc"), true, "Custom object equality true" });
    }

    @Test
    void containsValueReturnsTrueWhenValueIsPresent() {
        // given
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        // when
        boolean result = trackingMap.containsValue("A");
        // then
        assertTrue(result, "containsValue should return true for an existing value");
    }

    @Test
    void containsValueReturnsFalseWhenValueIsAbsent() {
        // given
        trackingMap.put("alpha", "A");
        trackingMap.put("beta", "B");
        // when
        boolean result = trackingMap.containsValue("C");
        // then
        assertFalse(result, "containsValue should return false when the value is not in the map");
    }

    @Test
    void containsValueDoesNotMarkKeyAsUsed() {
        // given
        trackingMap.put("first", "value1");
        trackingMap.put("second", "value2");
        // when – call containsValue (which must *not* count as a key usage)
        trackingMap.containsValue("value1");
        // then – no keys have been recorded as used
        assertEquals(0, trackingMap.keysUsed().size(), "keysUsed should remain empty after calling containsValue");
    }

    @Test
    void containsValueDoesNotPreventExpungeUnused() {
        // given
        trackingMap.put("one", "1");
        trackingMap.put("two", "2");
        // when – invoke containsValue (does not count as usage) and then expunge
        trackingMap.containsValue("1");
        trackingMap.expungeUnused();
        // then – both entries should be removed because no key was accessed
        assertEquals(0, trackingMap.size(), "All entries should be removed after expungeUnused when no keys were accessed");
        assertTrue(trackingMap.isEmpty(), "Map should be empty after expungeUnused");
    }

    @Test
    void containsValueHandlesNullValueCorrectly() {
        // given
        trackingMap.put("nullKey", null);
        trackingMap.put("nonNullKey", "value");
        // when
        boolean containsNull = trackingMap.containsValue(null);
        boolean containsValue = trackingMap.containsValue("value");
        boolean containsMissing = trackingMap.containsValue("missing");
        // then
        assertTrue(containsNull, "containsValue should return true for a stored null value");
        assertTrue(containsValue, "containsValue should return true for an existing non‑null value");
        assertFalse(containsMissing, "containsValue should return false for a value that is not present");
        // also verify that calling containsValue does not affect key‑usage tracking
        assertEquals(0, trackingMap.keysUsed().size(), "keysUsed must stay empty after calling containsValue with null or non‑null values");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicValueProvider")
    void containsValue_basicScenarios(Object queryValue, boolean expected, String description) {
        // Arrange – set up the map according to the description
        switch(description) {
            case "Map contains value \"apple\"":
                trackingMap.put("k1", "apple");
                break;
            case "Map does not contain value \"banana\"":
                trackingMap.put("k1", "apple");
                break;
            case "Map contains a null value":
                trackingMap.put("k1", null);
                break;
            case "Empty map – no null values":
                // leave map empty
                break;
            case "Multiple keys map to the same value \"duplicate\"":
                trackingMap.put("k1", "duplicate");
                trackingMap.put("k2", "duplicate");
                break;
            case "Case‑sensitive check – stored \"MixedCase\"":
                trackingMap.put("k1", "MixedCase");
                break;
            default:
                fail("Unexpected description: " + description);
        }
        // Act
        boolean actual = trackingMap.containsValue(queryValue);
        // Assert
        assertEquals(expected, actual, () -> "containsValue(" + queryValue + ") expected " + expected + " – " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalValueProvider")
    void containsValue_additionalTypes(Object queryValue, boolean expected, String description) {
        // Arrange – populate the map according to the description
        switch(description) {
            case "Integer value present":
                trackingMap.put("intKey", 42);
                break;
            case "Integer value absent":
                trackingMap.put("intKey", 42);
                break;
            case "Double.NaN present":
                trackingMap.put("nanKey", Double.NaN);
                break;
            case "Equal List instance":
                trackingMap.put("listKey", Arrays.asList(1, 2));
                break;
            case "Different order List":
                trackingMap.put("listKey", Arrays.asList(1, 2));
                break;
            case "Two null values present":
                trackingMap.put("null1", null);
                trackingMap.put("null2", null);
                break;
            case "No null values in non‑empty map":
                trackingMap.put("a", "A");
                trackingMap.put("b", "B");
                break;
            case "Custom object equality true":
                trackingMap.put("customKey", new CustomKey("abc"));
                break;
            default:
                fail("Unexpected description: " + description);
        }
        // Act
        boolean actual = trackingMap.containsValue(queryValue);
        // Assert
        assertEquals(expected, actual, () -> "containsValue(" + queryValue + ") expected " + expected + " – " + description);
    }

    @Test
    void containsValue_throwsWhenInternalMapIsNull() throws Exception {
        // Simulate a TrackingMap constructed with a null delegate via reflection
        Field internalMapField = TrackingMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(trackingMap, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> trackingMap.containsValue("test"), "When internalMap is null, containsValue should throw NullPointerException");
    }

    @Test
    void containsValue_propagatesUnsupportedOperationExceptionFromDelegate(@Mock Map<String, Object> throwingMap) {
        // Arrange – mock a map that throws on containsValue
        when(throwingMap.containsValue(any())).thenThrow(new UnsupportedOperationException("not supported"));
        // Build a TrackingMap that wraps the mocked map
        TrackingMap<String, Object> mapWithThrowingDelegate = new TrackingMap<>(throwingMap);
        // Act & Assert
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> mapWithThrowingDelegate.containsValue("test"), "UnsupportedOperationException from the delegate must propagate unchanged");
        assertEquals("not supported", ex.getMessage());
    }
}
