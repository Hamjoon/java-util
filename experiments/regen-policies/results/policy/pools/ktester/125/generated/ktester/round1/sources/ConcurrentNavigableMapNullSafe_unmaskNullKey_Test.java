package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentNavigableMapNullSafe_unmaskNullKey_Test {

    /**
     * The sentinel string used internally to represent a {@code null} key.
     */
    private static String NULL_KEY_SENTINEL;

    private TestableConcurrentNavigableMapNullSafe<String, Integer> map;

    /**
     * Test‑specific subclass that exposes {@code unmaskNullKey}.
     */
    private static class TestableConcurrentNavigableMapNullSafe<K, V> extends ConcurrentNavigableMapNullSafe<K, V> {

        TestableConcurrentNavigableMapNullSafe() {
            super();
        }

        /**
         * Public delegator to the protected method under test.
         */
        @SuppressWarnings("unchecked")
        K callUnmaskNullKey(Object maskedKey) {
            return super.unmaskNullKey(maskedKey);
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field that holds the sentinel value.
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
        // No resources to clean up for this simple test.
        map = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset static reference – not strictly required but keeps the test tidy.
        NULL_KEY_SENTINEL = null;
    }

    @Test
    void unmaskNullKey_returnsOriginalWhenNotSentinel() {
        // Normal (non‑null) key – should be returned unchanged (cast to K).
        String masked = "someKey";
        String result = map.callUnmaskNullKey(masked);
        assertEquals(masked, result, "unmaskNullKey should return the original key when it is not the sentinel.");
    }

    @Test
    void unmaskNullKey_returnsNullWhenSentinel() {
        // The internal sentinel represents a null key.
        String result = map.callUnmaskNullKey(NULL_KEY_SENTINEL);
        assertNull(result, "unmaskNullKey should translate the sentinel back to null.");
    }

    @Test
    void unmaskNullKey_handlesNullArgumentGracefully() {
        // Passing a literal null should simply be cast back to null.
        String result = map.callUnmaskNullKey(null);
        assertNull(result, "unmaskNullKey should return null when the argument itself is null.");
    }

    @Test
    void unmaskNullKey_withDifferentKeyTypes() {
        // Verify that the method works for a different generic type (Integer keys).
        TestableConcurrentNavigableMapNullSafe<Integer, String> intMap = new TestableConcurrentNavigableMapNullSafe<>();
        Integer masked = 42;
        Integer result = intMap.callUnmaskNullKey(masked);
        assertEquals(masked, result, "unmaskNullKey should correctly cast and return non‑sentinel keys of any type.");
    }

    @Test
    void unmaskNullKey_throwsClassCastExceptionWhenTypeMismatch() {
        // The map instance is typed with String keys. Supplying an Integer should cause a ClassCastException.
        Integer wrongTypeKey = 12345;
        assertThrows(ClassCastException.class, () -> map.callUnmaskNullKey(wrongTypeKey), "When the masked key type does not match the generic key type, unmaskNullKey must throw ClassCastException.");
    }
}
