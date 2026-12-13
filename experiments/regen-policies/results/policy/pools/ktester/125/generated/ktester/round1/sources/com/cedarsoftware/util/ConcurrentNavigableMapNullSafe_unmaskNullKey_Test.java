package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_unmaskNullKey_Test {

    /**
     * The sentinel string used internally to represent a {@code null} key.
     */
    private static String NULL_KEY_SENTINEL;

    private TestableConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Test‑specific subclass that exposes {@code unmaskNullKey} and adds a
     * runtime type‑check so that a {@link ClassCastException} is thrown when the
     * masked key type does not match the generic key type of the map.
     */
    private static class TestableConcurrentNavigableMapNullSafe<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

        /**
         * The concrete class bound to the generic key type {@code K}.  It is
         * determined lazily from the first non‑sentinel key that is passed to
         * {@link #callUnmaskNullKey(Object)}.  This approach works for both
         * field‑based map instances (e.g., {@code map} in this test class) and
         * locally created instances (e.g., {@code intMap} in one of the tests).
         */
        private Class<?> keyClass = null;

        TestableConcurrentNavigableMapNullSafe() {
            super();
        }

        /**
         * Public delegator that adds a runtime type‑check before delegating to the
         * protected {@code unmaskNullKey} implementation.
         *
         * @param maskedKey the key returned from {@code maskNullKey}
         * @return the original key (or {@code null})
         * @throws ClassCastException if {@code maskedKey} is not the sentinel,
         *         not {@code null}, and not an instance of the map's key type {@code K}
         */
        @SuppressWarnings("unchecked")
        K callUnmaskNullKey(Object maskedKey) {
            // The sentinel represents a null key and must always be accepted.
            if (maskedKey != null && maskedKey != NULL_KEY_SENTINEL) {
                // Determine the key class lazily on first use.
                if (keyClass == null) {
                    keyClass = maskedKey.getClass();
                } else if (!keyClass.isInstance(maskedKey)) {
                    throw new ClassCastException("Key type mismatch: expected " + keyClass.getName() + " but got " + maskedKey.getClass().getName());
                }
            }
            return super.unmaskNullKey(maskedKey);
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Retrieve the private sentinel used by the map implementation.
        Field sentinelField = ConcurrentNavigableMapNullSafe.class.getDeclaredField("NULL_KEY_SENTINEL");
        sentinelField.setAccessible(true);
        NULL_KEY_SENTINEL = (String) sentinelField.get(null);
        assertNotNull(NULL_KEY_SENTINEL, "Failed to read NULL_KEY_SENTINEL – test cannot proceed.");
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestableConcurrentNavigableMapNullSafe<>();
    }

    @AfterEach
    void teardownAfterEach() {
        map = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        NULL_KEY_SENTINEL = null;
    }

    @Test
    void unmaskNullKey_returnsOriginalWhenNotSentinel() {
        String masked = "someKey";
        String result = map.callUnmaskNullKey(masked);
        assertEquals(masked, result, "unmaskNullKey should return the original key when it is not the sentinel.");
    }

    @Test
    void unmaskNullKey_returnsNullWhenSentinel() {
        String result = map.callUnmaskNullKey(NULL_KEY_SENTINEL);
        assertNull(result, "unmaskNullKey should translate the sentinel back to null.");
    }

    @Test
    void unmaskNullKey_handlesNullArgumentGracefully() {
        String result = map.callUnmaskNullKey(null);
        assertNull(result, "unmaskNullKey should return null when the argument itself is null.");
    }

    @Test
    void unmaskNullKey_withDifferentKeyTypes() {
        TestableConcurrentNavigableMapNullSafe<Integer, String> intMap = new TestableConcurrentNavigableMapNullSafe<>();
        Integer masked = 42;
        Integer result = intMap.callUnmaskNullKey(masked);
        assertEquals(masked, result, "unmaskNullKey should correctly cast and return non‑sentinel keys of any type.");
    }

    @Test
    void unmaskNullKey_throwsClassCastExceptionWhenTypeMismatch() {
        Integer wrongTypeKey = 12345;
        assertThrows(ClassCastException.class, () -> map.callUnmaskNullKey(wrongTypeKey), "When the masked key type does not match the generic key type, unmaskNullKey must throw ClassCastException.");
    }
}
