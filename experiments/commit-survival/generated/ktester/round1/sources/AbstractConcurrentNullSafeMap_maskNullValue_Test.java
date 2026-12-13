package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_maskNullValue_Test {

    private ConcurrentMap<Object, Object> internalMap;

    private TestMap testMap;

    // used by the parameterized test
    private GenericTestMap genericTestMap;

    /**
     * Concrete implementation used only for exercising the protected methods with String values.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Concrete implementation that allows any Object as the value type.
     */
    private static class GenericTestMap extends AbstractConcurrentNullSafeMap<String, Object> {

        GenericTestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Simple user‑defined class for the custom‑object test case.
     */
    private static class Dummy {

        private final String id = "dummy";

        @Override
        public boolean equals(Object o) {
            return o instanceof Dummy && ((Dummy) o).id.equals(this.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return "Dummy{id='" + id + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test to avoid cross‑test interference.
        internalMap = new ConcurrentHashMap<>();
        testMap = new TestMap(internalMap);
        genericTestMap = new GenericTestMap(internalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly required but keeps the test tidy.
        internalMap.clear();
        internalMap = null;
        testMap = null;
        genericTestMap = null;
    }

    /**
     * Supplies the test data for {@link #maskNullValue_additional(Object, Object, String)}.
     *
     * Each {@code Arguments} consists of:
     *   1. The input value to pass to {@code maskNullValue}.
     *   2. The expected return value.
     *   3. A human‑readable description (used as the test name).
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> maskNullValueAdditionalProvider() {
        Dummy dummyInstance = new Dummy();
        return Stream.of(// Integer 0 (non‑null)
        org.junit.jupiter.params.provider.Arguments.of(0, 0, "When the supplied value is a non‑null Integer (0), maskNullValue should return the same Integer instance."), // Empty String
        org.junit.jupiter.params.provider.Arguments.of("", "", "When the supplied value is an empty String, maskNullValue should return the original empty String unchanged."), // Regular String (duplicate of basic case for confidence)
        org.junit.jupiter.params.provider.Arguments.of("sampleValue", "sampleValue", "When the supplied value is a non‑null regular String, maskNullValue should return the original String unchanged."), // Sentinel enum constant (should be treated as a normal non‑null value)
        org.junit.jupiter.params.provider.Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, "When the supplied value is already the sentinel enum constant, maskNullValue should return the same sentinel instance."), // Custom user‑defined object
        org.junit.jupiter.params.provider.Arguments.of(dummyInstance, dummyInstance, "When the supplied value is a non‑null instance of a user‑defined class (Dummy), maskNullValue should return the exact same instance unchanged."));
    }

    @Test
    void maskNullValue_returnsSentinelWhenValueIsNull() {
        // GIVEN
        String value = null;
        // WHEN
        Object masked = testMap.maskNullValue(value);
        // THEN
        assertEquals(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, masked, "maskNullValue should return the NULL_VALUE sentinel for a null argument");
    }

    @Test
    void maskNullValue_returnsSameObjectWhenValueIsNonNull() {
        // GIVEN
        String value = "non‑null value";
        // WHEN
        Object masked = testMap.maskNullValue(value);
        // THEN
        assertSame(value, masked, "maskNullValue should return the original object when it is not null");
    }

    /**
     * Parameterized test that covers a variety of non‑null values, ensuring that
     * {@code maskNullValue} returns the exact same instance (i.e., does not
     * perform any masking) for each case.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("maskNullValueAdditionalProvider")
    void maskNullValue_additional(Object inputValue, Object expectedValue, String description) {
        // WHEN
        Object masked = genericTestMap.maskNullValue(inputValue);
        // THEN
        if (expectedValue instanceof AbstractConcurrentNullSafeMap.NullSentinel) {
            // For the sentinel constant we want identity equality.
            assertSame(expectedValue, masked, () -> "Expected the sentinel instance to be returned unchanged: " + description);
        } else {
            // For all other objects, {@code assertEquals} also checks identity for immutable
            // types like Integer and String, and uses {@code equals} for custom objects.
            assertEquals(expectedValue, masked, () -> "maskNullValue should return the original value unchanged: " + description);
        }
    }
}
