package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_maskNullKey_Test {

    @Mock
    private ConcurrentMap<Object, Object> mockInternalMap;

    private TestMap testMap;

    /**
     * A concrete subclass that simply forwards the protected method.
     */
    private static class TestMap extends AbstractConcurrentNullSafeMap<Object, Object> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }

        /**
         * Public wrapper used by the test cases.
         */
        Object maskKey(Object key) {
            return maskNullKey(key);
        }
    }

    /**
     * Simple user‑defined key class for one of the test scenarios.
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
        // Initialise the concrete test map with the mocked internal map.
        testMap = new TestMap(mockInternalMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockInternalMap);
    }

    private static Stream<Arguments> maskNullKeyProvider() {
        return Stream.of(// null key → NULL_KEY sentinel
        Arguments.of(null, AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY), // ordinary non‑null keys
        Arguments.of("testKey", "testKey"), Arguments.of(42, 42), // a String that happens to match the sentinel name – treated as a normal key
        Arguments.of("NULL_KEY", "NULL_KEY"), // the actual sentinel enum constant – should be returned unchanged
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY));
    }

    private static Stream<Arguments> maskNullKeyAdditionalProvider() {
        // Prepare reusable objects so that the expected value is the same reference.
        Object obj = new Object();
        Boolean boolTrue = Boolean.TRUE;
        Character charA = 'a';
        String emptyString = "";
        int[] intArray = new int[] { 1, 2, 3 };
        CustomKey customKey = new CustomKey(5);
        return Stream.of(// enum constants other than NULL_KEY
        Arguments.of(AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE, AbstractConcurrentNullSafeMap.NullSentinel.NULL_VALUE), // a freshly created Object instance
        Arguments.of(obj, obj), // Boolean true
        Arguments.of(boolTrue, boolTrue), // Character 'a' (autoboxed)
        Arguments.of(charA, charA), // empty String
        Arguments.of(emptyString, emptyString), // int array – the method should not convert or copy it
        Arguments.of(intArray, intArray), // user‑defined class instance
        Arguments.of(customKey, customKey));
    }

    @Test
    @DisplayName("maskNullKey returns NULL_KEY sentinel when key is null")
    void maskNullKey_WithNullKey_ReturnsNullSentinel() {
        // GIVEN
        String key = null;
        // WHEN
        Object result = testMap.maskKey(key);
        // THEN
        assertEquals(AbstractConcurrentNullSafeMap.NullSentinel.NULL_KEY, result, "When the supplied key is null the method must return the NULL_KEY sentinel.");
    }

    @Test
    @DisplayName("maskNullKey returns the original key when key is non‑null")
    void maskNullKey_WithNonNullKey_ReturnsOriginalKey() {
        // GIVEN
        String key = "test-key";
        // WHEN
        Object result = testMap.maskKey(key);
        // THEN
        assertSame(key, result, "When the supplied key is non‑null the method must return the key itself.");
    }

    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("maskNullKeyProvider")
    @DisplayName("maskNullKey basic scenarios")
    void maskNullKey_BasicScenarios(Object key, Object expected) {
        // WHEN
        Object result = testMap.maskKey(key);
        // THEN
        assertSame(expected, result, () -> "maskNullKey should return the expected value for key: " + key);
    }

    @ParameterizedTest(name = "[{index}] key={0} → expected={1}")
    @MethodSource("maskNullKeyAdditionalProvider")
    @DisplayName("maskNullKey additional diverse key types")
    void maskNullKey_AdditionalScenarios(Object key, Object expected) {
        // WHEN
        Object result = testMap.maskKey(key);
        // THEN
        assertSame(expected, result, () -> "maskNullKey should return the exact same instance for key: " + key);
    }
}
