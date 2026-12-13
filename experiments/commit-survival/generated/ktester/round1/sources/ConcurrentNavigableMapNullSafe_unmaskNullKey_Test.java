package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_unmaskNullKey_Test {

    private TestMap map;

    private TestMapString mapString;

    /**
     * A concrete subclass that makes the protected methods visible for testing.
     */
    private static class TestMap extends ConcurrentNavigableMapNullSafe<String, Integer> {

        /**
         * Expose {@code maskNullKey} so we can obtain the sentinel value.
         */
        Object exposeMaskNullKey(String key) {
            return super.maskNullKey(key);
        }

        /**
         * Expose {@code unmaskNullKey} for direct testing.
         */
        @SuppressWarnings("unchecked")
        String exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass exposing protected methods for the default <String, Integer> map.
     */
    private static class TestMapString extends ConcurrentNavigableMapNullSafe<String, Integer> {

        Object exposeMaskNullKey(String key) {
            return super.maskNullKey(key);
        }

        @SuppressWarnings("unchecked")
        String exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass for generic type {@code Number}.
     */
    private static class TestMapNumber extends ConcurrentNavigableMapNullSafe<Number, Integer> {

        @SuppressWarnings("unchecked")
        Number exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass for generic type {@code Object}.
     */
    private static class TestMapObject extends ConcurrentNavigableMapNullSafe<Object, Integer> {

        @SuppressWarnings("unchecked")
        Object exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass for generic type {@code CharSequence}.
     */
    private static class TestMapCharSeq extends ConcurrentNavigableMapNullSafe<CharSequence, Integer> {

        @SuppressWarnings("unchecked")
        CharSequence exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
        mapString = new TestMapString();
    }

    /**
     * Retrieves the internal sentinel via reflection.
     */
    private static Object getSentinel() throws Exception {
        Field f = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        f.setAccessible(true);
        return f.get(null);
    }

    /**
     * Restores the sentinel after a test that manipulates it.
     */
    private static void setSentinel(Object value) throws Exception {
        Field f = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        f.setAccessible(true);
        f.set(null, value);
    }

    private static Stream<Arguments> basicScenarioProvider() {
        return Stream.of(// sentinel case – maskedKey will be replaced in test
        Arguments.of("sentinel", null, null), // regular key
        Arguments.of("regularKey", "regularKey", "regularKey"), // null argument (no sentinel match, cast returns null)
        Arguments.of("nullArgument", null, null), // type mismatch (Integer vs String) -> ClassCastException
        Arguments.of("typeMismatch", 123, ClassCastException.class));
    }

    private static Stream<Arguments> additionalScenarioProvider() {
        return Stream.of(// K=Number, maskedKey=Integer(42) -> returns the same Integer
        Arguments.of("Number generic with Integer key", 42, TestMapNumber.class, "sameObject"), // K=Object, maskedKey=new Object()
        Arguments.of("Object generic with fresh Object", new Object(), TestMapObject.class, "sameObject"), // K=String, maskedKey=StringBuilder -> ClassCastException
        Arguments.of("String generic with StringBuilder", new StringBuilder("regularKey"), TestMapString.class, ClassCastException.class), // K=CharSequence, maskedKey=StringBuilder -> returns same instance
        Arguments.of("CharSequence generic with StringBuilder", new StringBuilder("anyValue"), TestMapCharSeq.class, "sameObject"), // K=String, maskedKey regular non‑sentinel string
        Arguments.of("String generic with regular string", "someNonSentinelString", TestMapString.class, "someNonSentinelString"));
    }

    @Test
    void unmaskNullKey_returnsNullWhenSentinelProvided() {
        // Obtain the sentinel that represents a null key.
        Object sentinel = map.exposeMaskNullKey(null);
        // The sentinel should be a non‑null object.
        assertNotNull(sentinel, "Sentinel for null key must not be null");
        // When the sentinel is passed to unmaskNullKey, the result must be null.
        String result = map.exposeUnmaskNullKey(sentinel);
        assertNull(result, "unmaskNullKey should return null for the sentinel value");
    }

    @Test
    void unmaskNullKey_returnsOriginalKeyWhenNotSentinel() {
        String originalKey = "myKey";
        // Pass a regular (non‑sentinel) key to unmaskNullKey.
        String result = map.exposeUnmaskNullKey(originalKey);
        // The method should return the same instance (or an equal one).
        assertSame(originalKey, result, "unmaskNullKey should return the original key when it is not the sentinel");
    }

    @Test
    void unmaskNullKey_handlesDifferentObjectTypesGracefully() {
        // Although the map is typed with <String, Integer>, the protected method works with Object.
        // Pass an Integer as the masked key; it should be returned unchanged (cast to String will fail,
        // but the method itself does not perform a cast that would throw here because we capture the raw result).
        Object intKey = 42;
        // Just to ensure map is instantiated (already done in @BeforeEach)
        Object result = map.exposeMaskNullKey(null);
        // Direct call:
        Object unmasked = map.exposeUnmaskNullKey(intKey);
        assertSame(intKey, unmasked, "unmaskNullKey should return the provided object unchanged when it is not the sentinel");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("basicScenarioProvider")
    void unmaskNullKey_basicScenarios(String description, Object maskedKey, Object expected) throws Exception {
        // Resolve the actual key to be used (sentinel case needs reflection)
        Object key = maskedKey;
        if ("sentinel".equals(description)) {
            key = getSentinel();
        }
        if (expected instanceof Class && ((Class<?>) expected).equals(ClassCastException.class)) {
            // must be effectively final for the lambda
            Object finalKey = key;
            assertThrows(ClassCastException.class, () -> mapString.exposeUnmaskNullKey(finalKey), description);
        } else {
            String result = mapString.exposeUnmaskNullKey(key);
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalScenarioProvider")
    void unmaskNullKey_additionalScenarios(String description, Object maskedKey, Class<?> mapClass, Object expected) throws Exception {
        // Instantiate the appropriate map subclass based on the generic type required.
        Object result;
        if (mapClass == TestMapNumber.class) {
            TestMapNumber map = new TestMapNumber();
            result = map.exposeUnmaskNullKey(maskedKey);
        } else if (mapClass == TestMapObject.class) {
            TestMapObject map = new TestMapObject();
            result = map.exposeUnmaskNullKey(maskedKey);
        } else if (mapClass == TestMapCharSeq.class) {
            TestMapCharSeq map = new TestMapCharSeq();
            result = map.exposeUnmaskNullKey(maskedKey);
        } else {
            fail("Unsupported map class for test: " + mapClass);
            return;
        }
        if (expected instanceof Class && ((Class<?>) expected).equals(ClassCastException.class)) {
            // The call above should have thrown; we never reach here.
            fail("Expected ClassCastException but method returned: " + result);
        } else if ("sameObject".equals(expected)) {
            assertSame(maskedKey, result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    @Test
    void unmaskNullKey_throwsNPEWhenSentinelIsNull() throws Exception {
        // Preserve original sentinel to restore after test.
        Object originalSentinel = getSentinel();
        try {
            // Corrupt the static sentinel field.
            setSentinel(null);
            // Any call that attempts to evaluate NULL_KEY_SENTINEL.equals(...) should now NPE.
            assertThrows(NullPointerException.class, () -> mapString.exposeUnmaskNullKey("anyValue"), "When the sentinel field is null, unmaskNullKey should throw NullPointerException");
        } finally {
            // Restore original sentinel to avoid side‑effects on other tests.
            setSentinel(originalSentinel);
        }
    }
}
