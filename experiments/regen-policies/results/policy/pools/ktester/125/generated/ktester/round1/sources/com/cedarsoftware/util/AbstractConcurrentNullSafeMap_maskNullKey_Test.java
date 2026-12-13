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
class AbstractConcurrentNullSafeMap_maskNullKey_Test {

    private TestMap mapUnderTest;

    /**
     * Concrete test implementation exposing the protected API.
     * <p>
     * The map is declared with {@code Object} key/value types so that we can pass
     * any kind of object (String, Integer, custom classes, arrays, etc.) to the
     * {@code maskNullKey} method. This matches the intent of the parameterised
     * test which verifies the behaviour for a wide range of inputs.
     * </p>
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {

        TestMap(ConcurrentMap<Object, Object> internal) {
            super(internal);
        }

        /**
         * Public wrapper for the protected {@code maskNullKey}.
         *
         * @param key the key to be masked (may be {@code null})
         * @return the masked key object
         */
        Object maskNullKeyPublic(Object key) {
            return maskNullKey(key);
        }
    }

    /**
     * Simple user‑defined key class used in one of the test cases.
     */
    private static final class CustomKey {

        private final String id;

        CustomKey(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "CustomKey{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing map – no mocking required.
        ConcurrentMap<Object, Object> backing = new ConcurrentHashMap<>();
        mapUnderTest = new TestMap(backing);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the map to avoid cross‑test contamination.
        mapUnderTest.clear();
        mapUnderTest = null;
    }

    /**
     * Supplies the arguments for {@link #maskNullKey_variousInputs}.
     *
     * @return a stream of arguments matching the JSON test cases.
     */
    private static Stream<Arguments> maskNullKeyArguments() {
        // Sentinel constants for readability
        final AbstractConcurrentNullSafeMap.NullSentinel NULL_KEY_SENTINEL = AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY;
        final AbstractConcurrentNullSafeMap.NullSentinel NULL_VALUE_SENTINEL = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        // Various objects used in the test matrix
        Object genericObject = new Object();
        int[] intArray = new int[] { 1, 2, 3 };
        CustomKey customKey = new CustomKey("abc");
        return Stream.of(// --- Original JSON cases -------------------------------------------------
        Arguments.of("null key should be masked with NULL_KEY sentinel", null, NULL_KEY_SENTINEL), Arguments.of("non‑null String key should be returned unchanged", "exampleKey", "exampleKey"), Arguments.of("non‑null Integer key should be returned unchanged", 42, 42), Arguments.of("sentinel NULL_KEY passed as key should be returned unchanged", NULL_KEY_SENTINEL, NULL_KEY_SENTINEL), // --- Additional cases ----------------------------------------------------
        Arguments.of("new generic Object key should be returned unchanged (same instance)", genericObject, genericObject), Arguments.of("sentinel NULL_VALUE passed as key should be returned unchanged", NULL_VALUE_SENTINEL, NULL_VALUE_SENTINEL), Arguments.of("int[] array key should be returned unchanged (same reference)", intArray, intArray), Arguments.of("custom user‑defined key instance should be returned unchanged", customKey, customKey));
    }

    @Test
    void maskNullKey_returnsSameInstanceForNonNullKey() {
        // GIVEN
        String nonNullKey = "myKey";
        // WHEN
        Object result = mapUnderTest.maskNullKeyPublic(nonNullKey);
        // THEN
        assertSame(nonNullKey, result, "maskNullKey should return the original key instance when the key is non‑null");
    }

    @Test
    void maskNullKey_returnsNullKeySentinelForNullKey() {
        // GIVEN
        // key is null
        // WHEN
        Object result = mapUnderTest.maskNullKeyPublic(null);
        // THEN
        assertEquals(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, result, "maskNullKey should return the NULL_KEY sentinel when the key is null");
    }

    /**
     * Parameterized test that covers all scenarios described in the JSON test case list.
     *
     * <p>For each case we invoke {@code maskNullKeyPublic} and verify that:
     * <ul>
     *   <li>If the expected value is the same instance as the input (including arrays and custom objects),
     *       {@link Assertions#assertSame} is used.</li>
     *   <li>Otherwise {@link Assertions#assertEquals} is used (e.g., when {@code null} is transformed
     *       into the sentinel).</li>
     * </ul>
     *
     * @param description a short description of the test case (used for readability)
     * @param input       the key argument supplied to {@code maskNullKey}
     * @param expected    the value we expect the method to return
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("maskNullKeyArguments")
    void maskNullKey_variousInputs(String description, Object input, Object expected) {
        // WHEN
        Object result = mapUnderTest.maskNullKeyPublic(input);
        // THEN
        if (expected == input && expected != null) {
            // For non‑null reference types we expect the exact same instance.
            assertSame(expected, result, () -> "Expected the same instance for input: " + description);
        } else {
            // For transformed values (null → sentinel) we compare by equality.
            assertEquals(expected, result, () -> "Unexpected result for input: " + description);
        }
    }
}
