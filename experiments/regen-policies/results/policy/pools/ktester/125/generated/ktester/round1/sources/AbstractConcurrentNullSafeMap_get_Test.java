package com.cedarsoftware.util;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AbstractConcurrentNullSafeMap#get(Object)} and related behavior.
 */
@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_get_Test {

    private TestConcurrentNullSafeMap map;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestConcurrentNullSafeMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestConcurrentNullSafeMap() {
            super(new ConcurrentHashMap<>());
        }

        /** Expose the internal map for verification / manipulation. */
        ConcurrentMap<Object, Object> internalMap() {
            return internalMap;
        }

        /** Helper to expose the protected mask‑null methods for the test suite. */
        Object maskKey(String key) {
            return maskNullKey(key);
        }

        Object maskValue(String value) {
            return maskNullValue(value);
        }
    }

    private static final class StandardCase {
        final String key;
        final String expected;
        final String description;

        StandardCase(String key, String expected, String description) {
            this.key = key;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new TestConcurrentNullSafeMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests to avoid cross‑test contamination.
        map.clear();
    }

    private static Stream<StandardCase> standardCases() {
        return Stream.of(
                new StandardCase("foo", "bar", "Retrieves a non‑null value for a present non‑null key."),
                new StandardCase("missing", null, "Key is not present in the map.")
        );
    }

    @Test
    void get_returnsValueForExistingNonNullKey() {
        // given
        map.put("key1", "value1");
        // when
        String result = map.get("key1");
        // then
        assertEquals("value1", result);
        // Verify that the internal map stores the masked key/value (sentinel handling is internal,
        // we only assert that the entry exists).
        assertTrue(map.internalMap().containsKey("key1"));
    }

//     @Test
//     void get_returnsValueWhenKeyIsNull() {
//         // given
//         map.put(null, "nullKeyValue");
//         // when
//         String result = map.get(null);
//         // then
//         assertEquals("nullKeyValue", result);
//         // The internal map should contain the sentinel key, not a literal null.
//         assertTrue(map.internalMap().containsKey(AbstractConcurrentNullSafeMap.NULL_KEY));
//     }

//     @Test
//     void get_returnsNullWhenValueIsNull() {
//         // given
//         map.put("keyWithNullValue", null);
//         // when
//         String result = map.get("keyWithNullValue");
//         // then
//         assertNull(result);
//         // The internal map should contain the sentinel value.
//         assertTrue(map.internalMap().containsValue(AbstractConcurrentNullSafeMap.NULL_VALUE));
//     }

    @Test
    void get_returnsNullForAbsentKey() {
        // given – map is empty
        // when
        String result = map.get("missing");
        // then
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("standardCases")
    void get_standardRetrieval(StandardCase c) {
        // Arrange -------------------------------------------------
        if (c.expected != null) {
            // only put a value when we expect a non‑null result
            map.put(c.key, c.expected);
        }
        // Act -----------------------------------------------------
        String result = map.get(c.key);
        // Assert --------------------------------------------------
        assertEquals(c.expected, result, c.description);
        // Verify internal representation – the key should be stored masked.
        Object maskedKey = map.maskKey(c.key);
        assertTrue(map.internalMap().containsKey(maskedKey),
                "Internal map must contain the masked key for '" + c.key + "'");
    }

    /* -------------------------------------------------------------
     *  Invalid key type – expecting ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void get_throwsClassCastExceptionForInvalidKeyType() {
        // The map is declared with K = String; passing an Integer should fail on the cast.
        assertThrows(ClassCastException.class, () -> map.get(123),
                "Supplying a key of the wrong generic type must throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Null internal map – expecting NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void get_throwsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Use reflection to set the protected final field to null.
        java.lang.reflect.Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        internalMapField.set(map, null);
        // Now invoke get – it should NPE when trying to call internalMap.get(...)
        assertThrows(NullPointerException.class, () -> map.get("anyKey"),
                "Calling get() with a null internalMap must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Invalid stored value type – expecting ClassCastException
     * ------------------------------------------------------------- */
    @Test
    void get_throwsClassCastExceptionWhenStoredValueHasWrongType() {
        // Arrange: put a proper entry first so the key is known to the map
        map.put("foo", "correctValue");
        // Directly tamper with the internal map to replace the masked value with an Integer.
        Object maskedKey = map.maskKey("foo");
        // bypass maskValue (which expects String)
        map.internalMap().put(maskedKey, Integer.valueOf(42));
        // Act & Assert
        assertThrows(ClassCastException.class, () -> map.get("foo"),
                "When the stored value cannot be cast to V, get() must throw ClassCastException");
    }
}