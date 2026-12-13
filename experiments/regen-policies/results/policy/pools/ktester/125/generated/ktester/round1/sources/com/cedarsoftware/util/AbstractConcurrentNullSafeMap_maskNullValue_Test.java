package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_maskNullValue_Test {

    private TestMap map;

    /**
     * Concrete subclass used only for testing the protected behaviour with {@code String} values.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Expose the protected method so the test can call it.
         */
        Object maskNullValuePublic(String value) {
            return maskNullValue(value);
        }
    }

    /**
     * Concrete subclass that works with {@code Object} keys/values, enabling us to pass any type.
     */
    private static class ObjectTestMap extends AbstractConcurrentNullSafeMap<Object, Object> {

        ObjectTestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Expose the protected method for the parameterized test.
         */
        Object maskNullValuePublic(Object value) {
            return maskNullValue(value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a fresh ConcurrentHashMap for each test to avoid cross‑test contamination.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        map = new TestMap(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to help GC and keep the test isolated.
        map.clear();
    }

    /**
     * Supplies the test data extracted from the JSON description.
     *
     * @return a stream of arguments: input value, expected result, description
     */
    private static Stream<Arguments> maskNullValueProvider() {
        // Empty array instance – we want to assert the same reference is returned.
        Object[] emptyArray = new Object[0];
        return Stream.of(// null → NullSentinel.NULL_VALUE
        Arguments.of(null, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, "When the supplied value is null, the method should return the sentinel representing a null value."), // "testString" → "testString"
        Arguments.of("testString", "testString", "A non‑null String should be returned unchanged."), // 42 → 42
        Arguments.of(42, 42, "A non‑null Integer should be returned unchanged."), // "NullSentinel.NULL_VALUE" (as a plain String) → same String
        Arguments.of("NullSentinel.NULL_VALUE", "NullSentinel.NULL_VALUE", "If the caller passes the sentinel itself (which is non‑null), it should be returned unchanged, proving the method does not treat the sentinel as a special case."), // true → true
        Arguments.of(Boolean.TRUE, Boolean.TRUE, "A Boolean true value should be returned unchanged."), // false → false
        Arguments.of(Boolean.FALSE, Boolean.FALSE, "A Boolean false value should be returned unchanged."), // 3.14 → 3.14
        Arguments.of(3.14, 3.14, "A Double value should be returned unchanged."), // empty string → empty string
        Arguments.of("", "", "An empty String should be returned unchanged."), // empty array → same empty array reference
        Arguments.of(emptyArray, emptyArray, "An empty array should be returned unchanged (same reference)."), // actual enum constant → same enum constant
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, "Passing the actual NullSentinel.NULL_VALUE enum constant should be returned unchanged, proving the method does not treat the sentinel as a special case."));
    }

    @Test
    void maskNullValue_returnsSameObjectWhenValueIsNonNull() {
        // GIVEN
        String original = "non‑null value";
        // WHEN
        Object masked = map.maskNullValuePublic(original);
        // THEN
        assertSame(original, masked, "When the supplied value is non‑null, maskNullValue should return the original object unchanged.");
    }

    @Test
    void maskNullValue_returnsNullSentinelWhenValueIsNull() {
        // GIVEN
        String original = null;
        // WHEN
        Object masked = map.maskNullValuePublic(original);
        // THEN
        assertTrue(masked instanceof AbstractConcurrentNullSafeMap.NullSentinel, "When the supplied value is null, maskNullValue should return a NullSentinel instance.");
        assertEquals(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, masked, "The sentinel returned for a null value must be NullSentinel.NULL_VALUE.");
    }

    /**
     * Parameterized test that covers all JSON‑driven scenarios.
     *
     * @param input       the value passed to {@code maskNullValue}
     * @param expected    the expected return value
     * @param description textual description of the scenario (used as the test name)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("maskNullValueProvider")
    void maskNullValue_various(Object input, Object expected, String description) {
        // GIVEN a fresh map that accepts Object values
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        ObjectTestMap objectMap = new ObjectTestMap(internal);
        // WHEN
        Object result = objectMap.maskNullValuePublic(input);
        // THEN
        if (expected instanceof AbstractConcurrentNullSafeMap.NullSentinel) {
            // sentinel comparison – use identity to be explicit
            assertSame(expected, result, description);
        } else if (expected instanceof Object[] && expected == input) {
            // For the empty array case we expect the exact same reference back
            assertSame(expected, result, description);
        } else {
            // For all other immutable/value types, equals is sufficient
            assertEquals(expected, result, description);
        }
    }
}
