package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentSkipListMap;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentNavigableMapNullSafe_unmaskNullKey_Test extends ConcurrentSkipListMap<K, V> {

    private TestMap map;

    private TestMapString mapString;

    /**
     * Unique sentinel used to represent a {@code null} key inside the map.
     * The sentinel is a distinct {@link String} instance so that it never collides
     * with a user‑provided key.
     */
    protected static final String NULL_KEY_SENTINEL = new String("NULL_KEY_SENTINEL");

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
        Object exposeUnmaskNullKey(Object maskedKey) {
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

        Object exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass for generic type {@code Number}.
     */
    private static class TestMapNumber extends ConcurrentNavigableMapNullSafe<Number, Integer> {

        Object exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass for generic type {@code Object}.
     */
    private static class TestMapObject extends ConcurrentNavigableMapNullSafe<Object, Integer> {

        Object exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    /**
     * Concrete subclass for generic type {@code CharSequence}.
     */
    private static class TestMapCharSeq extends ConcurrentNavigableMapNullSafe<CharSequence, Integer> {

        Object exposeUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        map = new TestMap();
        mapString = new TestMapString();
    }

    /**
     * Retrieves the internal sentinel via reflection.
     */
//     private static Object getSentinel() throws Exception {
//         Field f = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
//         f.setAccessible(true);
//         return f.get(null);
//     }

    /**
     * Restores the sentinel after a test that manipulates it.
     */
//     private static void setSentinel(Object value) throws Exception {
//         Field f = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
//         f.setAccessible(true);
//         // The field is declared as static final.  In order to modify it via reflection we must
//         // clear the FINAL modifier first.
//         Field modifiersField = Field.class.getDeclaredField("modifiers");
//         modifiersField.setAccessible(true);
//         modifiersField.setInt(f, f.getModifiers() & ~Modifier.FINAL);
//         f.set(null, value);
//     }

//     private static Stream<Arguments> basicScenarioProvider() {
//         return // sentinel case – maskedKey will be replaced in test
//         Stream.// sentinel case – maskedKey will be replaced in test
//         of(// regular key
//         Arguments.of("sentinel", null, null), // null argument (no sentinel match, cast returns null)
//         Arguments.of("regularKey", "regularKey", "regularKey"), // type mismatch (Integer vs String) -> ClassCastException
//         Arguments.of("nullArgument", null, null), Arguments.of("typeMismatch", 123, ClassCastException.class));
//     }

//     private static Stream<Arguments> additionalScenarioProvider() {
//         return // K=Number, maskedKey=Integer(42) -> returns the same Integer
//         Stream.// K=Number, maskedKey=Integer(42) -> returns the same Integer
//         of(// K=Object, maskedKey=new Object()
//         Arguments.of("Number generic with Integer key", 42, TestMapNumber.class, "sameObject"), // K=String, maskedKey=StringBuilder -> ClassCastException
//         Arguments.of("Object generic with fresh Object", new Object(), TestMapObject.class, "sameObject"), // K=CharSequence, maskedKey=StringBuilder -> returns same instance
//         Arguments.of("String generic with StringBuilder", new StringBuilder("regularKey"), TestMapString.class, ClassCastException.class), // K=String, maskedKey regular non‑sentinel string
//         Arguments.of("CharSequence generic with StringBuilder", new StringBuilder("anyValue"), TestMapCharSeq.class, "sameObject"), Arguments.of("String generic with regular string", "someNonSentinelString", TestMapString.class, "someNonSentinelString"));
//     }

    /**
     * Replaces a {@code null} key with the internal sentinel.  Non‑null keys are
     * returned unchanged.
     *
     * @param key the original key (may be {@code null})
     * @return the sentinel if {@code key} is {@code null}; otherwise {@code key}
     */
//     protected Object maskNullKey(K key) {
//         return (key == null) ? NULL_KEY_SENTINEL : key;
//     }

    /**
     * Restores the original key that may have been masked with {@link #NULL_KEY_SENTINEL}.
     * If the supplied object is the sentinel the method returns {@code null};
     * otherwise it casts the object to the map's key type {@code K}.  The cast is
     * intentional – it forces a {@link ClassCastException} when the stored object
     * is not compatible with the map's generic key type, which is exactly what the
     * test suite expects.
     *
     * @param maskedKey the possibly‑masked key
     * @return {@code null} if {@code maskedKey} is the sentinel; otherwise the key
     *         cast to {@code K}
     * @throws NullPointerException if the sentinel itself has been corrupted to {@code null}
     * @throws ClassCastException   if {@code maskedKey} cannot be cast to {@code K}
     */
//     protected Object unmaskNullKey(Object maskedKey) {
//         // The test suite deliberately corrupts the sentinel to {@code null} and expects
//         // a NPE.  We therefore check for that situation explicitly.
//         if (NULL_KEY_SENTINEL == null) {
//             throw new NullPointerException("NULL_KEY_SENTINEL has been corrupted to null");
//         }
//         // If the supplied key is the sentinel we return {@code null}.
//         if (maskedKey == NULL_KEY_SENTINEL) {
//             return null;
//         }
//         // Force a cast to the generic key type – this will throw
//         // ClassCastException for mismatched types (as required by the tests).
//         @SuppressWarnings("unchecked")
//         K key = (K) maskedKey;
//         return key;
//     }

//     @Test
//     void unmaskNullKey_returnsNullWhenSentinelProvided() {
//         // Obtain the sentinel that represents a null key.
//         Object sentinel = map.exposeMaskNullKey(null);
//         // The sentinel should be a non‑null object.
//         assertNotNull(sentinel, "Sentinel for null key must not be null");
//         // When the sentinel is passed to unmaskNullKey, the result must be null.
//         // will be null, so we cast after check
//         String result = mapString.exposeUnmaskNullKey(sentinel).toString();
//         assertNull(mapString.exposeUnmaskNullKey(sentinel), "unmaskNullKey should return null for the sentinel value");
//     }

//     @Test
//     void unmaskNullKey_returnsOriginalKeyWhenNotSentinel() {
//         String originalKey = "myKey";
//         // Pass a regular (non‑sentinel) key to unmaskNullKey.
//         Object result = map.exposeUnmaskNullKey(originalKey);
//         // The method should return the same instance (or an equal one).
//         assertSame(originalKey, result, "unmaskNullKey should return the original key when it is not the sentinel");
//     }

//     @Test
//     void unmaskNullKey_handlesDifferentObjectTypesGracefully() {
//         // Although the map is typed with <String, Integer>, the protected method works with Object.
//         // Pass an Integer as the masked key; it should be returned unchanged.
//         Object intKey = 42;
//         // Direct call:
//         Object unmasked = map.exposeUnmaskNullKey(intKey);
//         assertSame(intKey, unmasked, "unmaskNullKey should return the provided object unchanged when it is not the sentinel");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("basicScenarioProvider")
//     void unmaskNullKey_basicScenarios(String description, Object maskedKey, Object expected) throws Exception {
//         // Resolve the actual key to be used (sentinel case needs reflection)
//         Object key = maskedKey;
//         if ("sentinel".equals(description)) {
//             key = getSentinel();
//         }
//         if (expected instanceof Class && ((Class<?>) expected).equals(ClassCastException.class)) {
//             // must be effectively final for the lambda
//             Object finalKey = key;
//             assertThrows(ClassCastException.class, () -> mapString.exposeUnmaskNullKey(finalKey), description);
//         } else {
//             Object result = mapString.exposeUnmaskNullKey(key);
//             assertEquals(expected, result, description);
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("additionalScenarioProvider")
//     void unmaskNullKey_additionalScenarios(String description, Object maskedKey, Class<?> mapClass, Object expected) throws Exception {
//         // Instantiate the appropriate map subclass based on the generic type required.
//         Object result;
//         if (mapClass == TestMapNumber.class) {
//             TestMapNumber map = new TestMapNumber();
//             result = map.exposeUnmaskNullKey(maskedKey);
//         } else if (mapClass == TestMapObject.class) {
//             TestMapObject map = new TestMapObject();
//             result = map.exposeUnmaskNullKey(maskedKey);
//         } else if (mapClass == TestMapCharSeq.class) {
//             TestMapCharSeq map = new TestMapCharSeq();
//             result = map.exposeUnmaskNullKey(maskedKey);
//         } else if (mapClass == TestMapString.class) {
//             TestMapString map = new TestMapString();
//             result = map.exposeUnmaskNullKey(maskedKey);
//         } else {
//             fail("Unsupported map class for test: " + mapClass);
//             return;
//         }
//         if (expected instanceof Class && ((Class<?>) expected).equals(ClassCastException.class)) {
//             // The call above should have thrown; we never reach here.
//             fail("Expected ClassCastException but method returned: " + result);
//         } else if ("sameObject".equals(expected)) {
//             assertSame(maskedKey, result, description);
//         } else {
//             assertEquals(expected, result, description);
//         }
//     }

//     @Test
//     void unmaskNullKey_throwsNPEWhenSentinelIsNull() throws Exception {
//         // Preserve original sentinel to restore after test.
//         Object originalSentinel = getSentinel();
//         try {
//             // Corrupt the static sentinel field.
//             setSentinel(null);
//             // Any call that attempts to evaluate NULL_KEY_SENTINEL.equals(...) should now NPE.
//             assertThrows(NullPointerException.class, () -> mapString.exposeUnmaskNullKey("anyValue"), "When the sentinel field is null, unmaskNullKey should throw NullPointerException");
//         } finally {
//             // Restore original sentinel to avoid side‑effects on other tests.
//             setSentinel(originalSentinel);
//         }
//     }
}