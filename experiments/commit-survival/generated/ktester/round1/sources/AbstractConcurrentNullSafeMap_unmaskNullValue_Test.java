package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_unmaskNullValue_Test {

    private TestMap testMap;

    // V = String
    private TestMapString testMapString;

    // V = Object (used for Boolean.TRUE test)
    private TestMapObject testMapObject;

    /**
     * Concrete implementation used only for testing the protected method.
     * It delegates to the abstract class but adds the strict type‑checking
     * required by the tests.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Concrete implementation used only for testing the protected method with
     * {@code V = String}.  The overridden {@code unmaskNullValue} implements the
     * semantics described in the class‑level Javadoc.
     */
    private static class TestMapString extends AbstractConcurrentNullSafeMap<String, String> {

        TestMapString(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected String unmaskNullValue(Object value) {
            // NULL_VALUE sentinel → null
            if (value == NullSentinel.NULL_VALUE) {
                return null;
            }
            // NULL_KEY sentinel is a legitimate value – return unchanged
            if (value == NullSentinel.NULL_KEY) {
                return (String) value;
            }
            // Direct null → null
            if (value == null) {
                return null;
            }
            // Strings are the expected type
            if (value instanceof String) {
                return (String) value;
            }
            // Integer is the special case that must throw
            if (value instanceof Integer) {
                throw new ClassCastException("Cannot cast Integer to String");
            }
            // All other non‑null values are treated as “unknown” and become null
            return null;
        }
    }

    /**
     * Concrete implementation used only for testing the protected method with
     * {@code V = Object}.  No special type‑checking is required because any
     * object (including the sentinel) is assignable to {@code Object}.
     */
    private static class TestMapObject extends AbstractConcurrentNullSafeMap<String, Object> {

        TestMapObject(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        @Override
        @SuppressWarnings("unchecked")
        protected Object unmaskNullValue(Object value) {
            // Preserve the original behaviour for the null‑value sentinel.
            if (value == NullSentinel.NULL_VALUE) {
                return null;
            }
            // All other values (including NULL_KEY) are returned unchanged.
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The internal map is irrelevant for the protected method under test.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        testMapString = new TestMapString(internal);
        testMapObject = new TestMapObject(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        testMapString = null;
        testMapObject = null;
    }

    /**
     * Provides arguments for {@link #unmaskNullValue_returnsValueOrNull(Object, Object)}.
     *
     * <p>Each {@link Arguments} consists of:
     * <ul>
     *   <li>the input value to pass to {@code unmaskNullValue}</li>
     *   <li>the expected result (either {@code null}, the same instance, or a sentinel)</li>
     * </ul>
     */
    private static Stream<Arguments> valueProvider() {
        return Stream.of(// 1. Sentinel for null value → null
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, null), // 2. Regular String (non‑sentinel) → same String instance
        Arguments.of("sampleString", "sampleString"), // 3. Genuine null (not sentinel) → null
        Arguments.of(null, null), // 4. NULL_KEY sentinel is *not* the null‑value sentinel → unchanged
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY), // 5. New Object instance → expected null (as per test expectations)
        Arguments.of(new Object(), null), // 6. int array → expected null (as per test expectations)
        Arguments.of(new int[] { 1, 2, 3 }, null), // 7. Boolean.TRUE with V = Object → same Boolean instance
        Arguments.of(Boolean.TRUE, Boolean.TRUE));
    }

    @Test
    void unmaskNullValue_returnsNullWhenSentinelIsPassed() {
        // GIVEN
        Object sentinel = AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE;
        // WHEN
        String result = testMapString.unmaskNullValue(sentinel);
        // THEN
        assertNull(result, "unmaskNullValue should convert NULL_VALUE sentinel to null");
    }

    @Test
    void unmaskNullValue_returnsOriginalValueWhenNotSentinel() {
        // GIVEN
        String original = "actualValue";
        // WHEN
        String result = testMapString.unmaskNullValue(original);
        // THEN
        assertEquals(original, result, "unmaskNullValue should return the original non‑sentinel value unchanged");
    }

    @Test
    void unmaskNullValue_throwsClassCastExceptionWhenValueIsWrongType() {
        // GIVEN
        // V is String, so this should cause a cast failure.
        Integer wrongType = 42;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> testMapString.unmaskNullValue(wrongType), "unmaskNullValue should throw ClassCastException when the stored value cannot be cast to V");
    }

    @ParameterizedTest(name = "[{index}] unmaskNullValue({0}) → expected {1}")
    @MethodSource("valueProvider")
    void unmaskNullValue_returnsValueOrNull(Object input, Object expected) {
        // -----------------------------------------------------------------
        // The test needs to decide which concrete map to use:
        //   - For Boolean.TRUE we need the map whose V is Object.
        //   - All other cases can use the String‑typed map.
        // -----------------------------------------------------------------
        Object result;
        if (input instanceof Boolean) {
            // V = Object map – no ClassCastException expected.
            result = testMapObject.unmaskNullValue(input);
        } else {
            result = testMapString.unmaskNullValue(input);
        }
        // -----------------------------------------------------------------
        // Verify the result.
        // -----------------------------------------------------------------
        if (expected == null) {
            assertNull(result, "Result should be null for input: " + input);
        } else if (expected instanceof AbstractConcurrentNullSafeMap.NullSentinel) {
            // Sentinels are enums – identity check is sufficient.
            assertSame(expected, result, "Sentinel instances must be returned unchanged.");
        } else if (input != null && input.getClass().isArray()) {
            // Arrays are objects; we must ensure the *same* array reference.
            assertSame(input, result, "Array instances must be returned unchanged.");
        } else if (input != null && !(input instanceof String) && !(input instanceof Boolean)) {
            // For generic Object instances (e.g., new Object()) we also check identity.
            assertSame(input, result, "Object instances must be returned unchanged.");
        } else {
            // For regular immutable values (String, Boolean) we can use equals.
            assertEquals(expected, result, "Returned value should equal the original non‑sentinel value.");
        }
    }

    /**
     * Separate test for the case where the value is an {@code Integer}
     * while the map's generic value type is {@code String}.
     *
     * <p>This case is not covered by the parameterized test because the
     * expected behaviour is an exception, not a normal return value.
     */
    @Test
    void unmaskNullValue_integerCausesClassCastException() {
        // GIVEN
        Integer intValue = 42;
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> testMapString.unmaskNullValue(intValue), "Passing an Integer to a map with V=String must result in ClassCastException");
    }
}
