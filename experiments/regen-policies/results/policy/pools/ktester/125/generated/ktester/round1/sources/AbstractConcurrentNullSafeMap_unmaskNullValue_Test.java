package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.AbstractConcurrentNullSafeMap.NullSentinel.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_unmaskNullValue_Test {

    @Mock
    private ConcurrentMap<Object, Object> // not used directly, but required by ctor
    mockInternalMap;

    private TestMap mapUnderTest;

    /**
     * Concrete subclass used only for exercising the protected methods of the abstract class.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
        // No additional behaviour is required for the tests that target `unmaskNullValue`.
    }

    /**
     * Concrete subclass used only for exercising the protected methods of the abstract class.
     */
    private static class TestMapStringString extends AbstractConcurrentNullSafeMap<String, String> {

        TestMapStringString(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass where the value type is {@code Integer}. Used to verify that an {@code Integer}
     *  value is returned unchanged when the generic type matches.
     */
    private static class TestMapStringInteger extends AbstractConcurrentNullSafeMap<String, Integer> {

        TestMapStringInteger(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Subclass where the value type is {@code Object}. Used to verify that the
     *  {@link NullSentinel#NULL_KEY} sentinel is returned as‑is (no special handling).
     */
    private static class TestMapStringObject extends AbstractConcurrentNullSafeMap<String, Object> {

        TestMapStringObject(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete test map with a mocked backing map.
        mapUnderTest = new TestMap(mockInternalMap);
    }

    @Test
    void unmaskNullValueReturnsNullWhenSentinelIsPassed() {
        // GIVEN a sentinel that represents a null value
        Object sentinel = NULL_VALUE;
        // WHEN the sentinel is passed to unmaskNullValue
        String result = mapUnderTest.unmaskNullValue(sentinel);
        // THEN the method should return null
        assertNull(result, "Expected null when unmasking NullSentinel.NULL_VALUE");
    }

    @Test
    void unmaskNullValueReturnsOriginalObjectWhenNotSentinel() {
        // GIVEN a regular (non‑null) value
        String original = "someValue";
        // WHEN the value is passed to unmaskNullValue
        String result = mapUnderTest.unmaskNullValue(original);
        // THEN the same value should be returned unchanged
        assertSame(original, result, "Expected the original value to be returned unchanged");
    }

    @Test
    void unmaskNullValueHandlesExplicitNullGracefully() {
        // GIVEN an explicit null reference (this situation should not normally occur because
        // the map replaces null values with a sentinel, but the method must still behave sensibly)
        Object nullRef = null;
        // WHEN the null reference is passed to unmaskNullValue
        String result = mapUnderTest.unmaskNullValue(nullRef);
        // THEN the method should simply return null
        assertNull(result, "Expected null when unmasking an explicit null reference");
    }

    @Test
    void unmaskNullValueReturnsIntegerWhenValueTypeMatches() {
        // GIVEN a map whose value type is Integer and an Integer value
        TestMapStringInteger intMap = new TestMapStringInteger(mockInternalMap);
        Integer original = 12345;
        // WHEN the Integer is passed to unmaskNullValue
        Integer result = intMap.unmaskNullValue(original);
        // THEN the same Integer should be returned unchanged
        assertEquals(original, result, "Expected the Integer value to be returned unchanged");
    }

    @Test
    void unmaskNullValueReturnsNullKeySentinelAsIs() {
        // GIVEN a map whose value type is Object and the NULL_KEY sentinel
        TestMapStringObject objectMap = new TestMapStringObject(mockInternalMap);
        Object sentinel = NULL_KEY;
        // WHEN the sentinel is passed to unmaskNullValue
        Object result = objectMap.unmaskNullValue(sentinel);
        // THEN the sentinel should be returned unchanged (no special unmasking)
        assertSame(sentinel, result, "Expected NullSentinel.NULL_KEY to be returned unchanged");
    }

    @Test
    void unmaskNullValueThrowsClassCastExceptionWhenIncompatible() {
        // GIVEN a map whose value type is String but an Integer is supplied
        Integer incompatibleValue = 999;
        // WHEN the Integer is passed to unmaskNullValue
        // THEN a ClassCastException should be thrown because the unchecked cast to String fails
        assertThrows(ClassCastException.class, () -> mapUnderTest.unmaskNullValue(incompatibleValue), "Expected ClassCastException when unmasking a value incompatible with the map's generic type");
    }
}
