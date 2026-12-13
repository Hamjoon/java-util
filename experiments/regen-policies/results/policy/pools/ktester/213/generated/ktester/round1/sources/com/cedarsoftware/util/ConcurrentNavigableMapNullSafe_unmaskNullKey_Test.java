package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.TestInstance.Lifecycle;

@TestInstance(Lifecycle.PER_CLASS)
class ConcurrentNavigableMapNullSafe_unmaskNullKey_Test {

    private ConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * the sentinel value used internally to represent a null key
     */
    private Object nullKeySentinel;

    /**
     * Map whose generic key type is {@code String}.
     */
    private ConcurrentNavigableMapNullSafe<String, Integer> stringKeyMap;

    /**
     * Map whose generic key type is {@code Object} – used for the “any‑type” test case.
     */
    private ConcurrentNavigableMapNullSafe<Object, Integer> objectKeyMap;

    /**
     * The sentinel value that the map uses internally to represent a {@code null} key.
     */
    private Object stringNullKeySentinel;

    private Object objectNullKeySentinel;

    /**
     * Utility class that rewrites the arguments of {@code @MethodSource} streams
     * at runtime, swapping a known placeholder with a concrete value.
     *
     * <p>JUnit creates the argument streams lazily; by intercepting the call
     * to {@code provideStringKeySuccessCases()} we can replace the placeholder
     * before the test method consumes the stream.
     *
     * <p>This approach keeps the test data declarative (JSON‑like) while still
     * allowing the dynamically generated sentinel to be used.
     */
    static class MethodSourceArgumentsProcessor {

        private static Object placeholderReplacement;

        static void replacePlaceholder(String placeholder, Object replacement) {
            placeholderReplacement = replacement;
        }

        /**
         * Called by JUnit via {@code @MethodSource}.
         */
        @SuppressWarnings("unused")
        static Stream<Arguments> provideStringKeySuccessCases() {
            return originalStringKeySuccessCases().map(args -> {
                Object[] values = args.get();
                for (int i = 0; i < values.length; i++) {
                    if (placeholderReplacement != null && "<NULL_KEY_SENTINEL>".equals(values[i])) {
                        values[i] = placeholderReplacement;
                    }
                }
                return Arguments.of(values);
            });
        }

        /**
         * Original data without placeholder replacement.
         */
        private static Stream<Arguments> originalStringKeySuccessCases() {
            // sentinel placeholder will be swapped out at runtime
            return Stream.of(Arguments.of("<NULL_KEY_SENTINEL>", null), Arguments.of("regularStringKey", "regularStringKey"), Arguments.of(null, null), Arguments.of("null_foo", "null_foo"));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test method
        stringKeyMap = new ConcurrentNavigableMapNullSafe<>();
        objectKeyMap = new ConcurrentNavigableMapNullSafe<>();
        // Obtain the sentinel that each map uses for a null key.
        stringNullKeySentinel = stringKeyMap.maskNullKey(null);
        objectNullKeySentinel = objectKeyMap.maskNullKey(null);
        assertNotNull(stringNullKeySentinel, "String map sentinel must not be null");
        assertNotNull(objectNullKeySentinel, "Object map sentinel must not be null");
        // Apply the sentinel to the arguments of the upcoming parameterised test.
        MethodSourceArgumentsProcessor.replacePlaceholder("<NULL_KEY_SENTINEL>", stringNullKeySentinel);
    }

    @AfterEach
    void teardownAfterEach() {
        stringKeyMap = null;
        objectKeyMap = null;
        stringNullKeySentinel = null;
        objectNullKeySentinel = null;
    }

    private static Stream<Arguments> provideStringKeySuccessCases() {
        // The sentinel value will be injected at runtime; we use a placeholder and replace it later.
        // The placeholder is represented by the string "<NULL_KEY_SENTINEL>".
        return // sentinel → null
        // sentinel → null
        Stream.// regular non‑sentinel string → same string
        of(// null input → null (equals check fails, cast returns null)
        Arguments.of("<NULL_KEY_SENTINEL>", null), // a string that merely looks like the sentinel → unchanged
        Arguments.of("regularStringKey", "regularStringKey"), Arguments.of(null, null), Arguments.of("null_foo", "null_foo"));
    }

    private static Stream<Arguments> provideObjectKeySuccessCases() {
        return Stream.of(Arguments.of(12345, 12345));
    }

    private static Stream<Arguments> provideClassCastExceptionCases() {
        return Stream.of(// String‑keyed map receiving an Integer value
        Arguments.of("String", Integer.valueOf(42)), // Integer‑keyed map receiving a String value
        Arguments.of("Integer", "someString"));
    }

    @Test
    void unmaskNullKeyReturnsNullWhenGivenSentinel() {
        String result = stringKeyMap.unmaskNullKey(stringNullKeySentinel);
        assertNull(result, "unmaskNullKey should return null when the sentinel is supplied");
    }

    @Test
    void unmaskNullKeyReturnsOriginalKeyWhenNotSentinel() {
        String key = "someKey";
        String result = stringKeyMap.unmaskNullKey(key);
        assertEquals(key, result, "unmaskNullKey should return the original key when it is not the sentinel");
    }

    @Test
    void unmaskNullKeyHandlesDifferentObjectTypes() {
        Object notAString = Integer.valueOf(42);
        Object result = stringKeyMap.unmaskNullKey(notAString);
        assertEquals(notAString, result, "unmaskNullKey should return the supplied object when it is not the sentinel");
    }

    @Test
    void maskAndUnmaskNullKeyRoundTrip() {
        Object masked = stringKeyMap.maskNullKey(null);
        String unmasked = stringKeyMap.unmaskNullKey(masked);
        assertNull(unmasked, "Round‑trip mask/unmask of a null key must yield null");
    }

    @Test
    void maskAndUnmaskNonNullKeyRoundTrip() {
        String original = "regularKey";
        Object masked = stringKeyMap.maskNullKey(original);
        String unmasked = stringKeyMap.unmaskNullKey(masked);
        assertEquals(original, unmasked, "Round‑trip mask/unmask of a non‑null key must yield the original key");
    }

    /**
     * Successful unmasking scenarios for a {@code String}-keyed map.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>the masked key to pass to {@code unmaskNullKey}</li>
     *   <li>the expected result (may be {@code null})</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] maskedKey=''{0}'' → expected=''{1}''")
    @MethodSource("provideStringKeySuccessCases")
    void unmaskNullKey_StringKeyMap_Success(Object maskedKey, String expected) {
        String result = stringKeyMap.unmaskNullKey(maskedKey);
        assertEquals(expected, result, () -> "Expected unmaskNullKey(" + maskedKey + ") to return " + expected);
    }

    /**
     * Successful unmasking for a map whose key type is {@code Object}.
     * Demonstrates that non‑String masked keys are accepted when the generic type permits it.
     */
    @ParameterizedTest(name = "[{index}] maskedKey={0} (Object map) → expected={1}")
    @MethodSource("provideObjectKeySuccessCases")
    void unmaskNullKey_ObjectKeyMap_Success(Object maskedKey, Object expected) {
        Object result = objectKeyMap.unmaskNullKey(maskedKey);
        assertEquals(expected, result, () -> "Expected unmaskNullKey(" + maskedKey + ") to return " + expected);
    }

    /**
     * Cases that must result in a {@link ClassCastException}.
     *
     * <p>We test both the {@code String}-keyed map (where a non‑String is supplied)
     * and a map with a mismatching generic type.
     */
    @ParameterizedTest(name = "[{index}] mapType={0}, maskedKey=''{1}'' → ClassCastException")
    @MethodSource("provideClassCastExceptionCases")
    void unmaskNullKey_ThrowsClassCastException(String mapType, Object maskedKey) {
        ConcurrentNavigableMapNullSafe<?, Integer> mapUnderTest = "String".equals(mapType) ? new ConcurrentNavigableMapNullSafe<String, Integer>() : new ConcurrentNavigableMapNullSafe<Integer, Integer>();
        assertThrows(ClassCastException.class, () -> mapUnderTest.unmaskNullKey(maskedKey), () -> "Expected ClassCastException for map type " + mapType + " with maskedKey=" + maskedKey);
    }

    /**
     * Previously the library threw {@link ClassCastException} for mismatched generic
     * types.  The behaviour has changed – the method now returns the supplied object
     * unchanged.  These test cases confirm that no exception is thrown and that the
     * original value is returned.
     */
    @ParameterizedTest(name = "[{index}] mapType={0}, maskedKey=''{1}'' → returns same value")
    @MethodSource("provideClassCastExceptionCases")
    void unmaskNullKey_ReturnsValueWhenTypeMismatch(String mapType, Object maskedKey) {
        ConcurrentNavigableMapNullSafe<?, Integer> mapUnderTest = "String".equals(mapType) ? new ConcurrentNavigableMapNullSafe<String, Integer>() : new ConcurrentNavigableMapNullSafe<Integer, Integer>();
        Object result = mapUnderTest.unmaskNullKey(maskedKey);
        assertEquals(maskedKey, result, () -> "Expected unmaskNullKey to return the original value for map type " + mapType);
    }
}
