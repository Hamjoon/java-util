package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_get_Test {

    private TestMap map;

    /* --------------------------------------------------------------------- */
    /* Helper concrete map implementations                                    */
    /* --------------------------------------------------------------------- */

    /** Simple concrete implementation for <String,String> maps. */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {
        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /** Concrete implementation for maps with arbitrary key type and Object values. */
    private static final class TestMapObjKeyVal extends AbstractConcurrentNullSafeMap<Object, Object> {
        TestMapObjKeyVal(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /** Concrete implementation for maps with String keys but Object values. */
    private static final class TestMapObjVal extends AbstractConcurrentNullSafeMap<String, Object> {
        TestMapObjVal(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /** Helper key class whose equals is based on an id field. */
    private static final class MyKey {
        private final int id;

        MyKey(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof MyKey) && ((MyKey) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Integer.hashCode(id);
        }

        @Override
        public String toString() {
            return "MyKey{" + id + '}';
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test lifecycle                                                       */
    /* --------------------------------------------------------------------- */

    @BeforeEach
    void setupBeforeEach() {
        // Use a real ConcurrentHashMap as the backing store for the default map.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        map = new TestMap(internal);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared between tests to avoid cross‑test contamination.
        map.clear();
    }

    /* --------------------------------------------------------------------- */
    /* Parameterized test data                                               */
    /* --------------------------------------------------------------------- */

    private static Stream<Arguments> provideBranchCoverageCases() {
        return Stream.of(
                // existing key with a non‑null value
                Arguments.of("existingKey", "value1", null),
                // existing key with a null value
                Arguments.of("nullValueKey", null, null),
                // null key with a non‑null value
                Arguments.of(null, "nullKeyValue", null),
                // missing key (should return null, no exception)
                Arguments.of("missingKey", null, null),
                // wrong key type – expect ClassCastException
                Arguments.of(12345, null, ClassCastException.class)
        );
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    void getReturnsValueForExistingKey() {
        String key = "key1";
        String value = "value1";
        map.put(key, value);
        String result = map.get(key);
        assertEquals(value, result, "get should return the value previously put for the key");
    }

    @Test
    void getReturnsNullWhenKeyIsAbsent() {
        String missingKey = "doesNotExist";
        String result = map.get(missingKey);
        assertNull(result, "get should return null for a key that is not present");
    }

    @Test
    void getHandlesNullKeyAndNullValue() {
        map.put(null, null);
        String result = map.get(null);
        assertNull(result, "get should correctly return null when both key and value are null");
    }

    @Test
    void getHandlesNullValueForNonNullKey() {
        String key = "keyWithNullValue";
        map.put(key, null);
        String result = map.get(key);
        assertNull(result, "get should return null when the stored value is null");
    }

    @Test
    void getReturnsNullWhenValueIsNull() {
        map.put("nullValueKey", null);
        assertNull(map.get("nullValueKey"), "get should return null for a key whose value is null");
    }

    @Test
    void getReturnsValueForNullKey() {
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.get(null), "get should retrieve the value stored for a null key");
    }

    @Test
    void getReturnsNullWhenNullKeyAbsent() {
        assertNull(map.get(null), "get should return null when no entry exists for a null key");
    }

    @Test
    void getThrowsClassCastExceptionForWrongKeyType() {
        assertThrows(ClassCastException.class, () -> map.get(12345),
                "get should propagate ClassCastException when key type is incompatible");
    }

    @Test
    void getFindsValueWhenKeyIsEqualButNotIdentical() {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMapObjKeyVal objMap = new TestMapObjKeyVal(internal);
        MyKey storedKey = new MyKey(1);
        objMap.put(storedKey, "valueForEqualKey");
        MyKey lookupKey = new MyKey(1);
        assertEquals("valueForEqualKey", objMap.get(lookupKey),
                "get should locate the entry using equals() semantics, not object identity");
    }

    @Test
    void getReturnsIntegerValueWhenMapIsTypedToObject() {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMapObjVal objValMap = new TestMapObjVal(internal);
        objValMap.put("numericKey", 42);
        assertEquals(42, objValMap.get("numericKey"),
                "get should return the stored Integer value unchanged");
    }

    @Test
    void getThrowsClassCastExceptionWhenStoredValueTypeDiffersFromGeneric() {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMap stringMap = new TestMap(internal);
        // Bypass type‑safe put() by inserting directly into the internal map.
        internal.put(stringMap.maskNullKey("validKey"), 99);
        // Retrieval should attempt to cast Integer to String and fail.
        assertThrows(ClassCastException.class, () -> stringMap.get("validKey"),
                "get should throw ClassCastException when the stored value cannot be cast to V");
    }

    @Test
    void getThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMap faultyMap = new TestMap(internal);
        // Nullify the final field `internalMap` via reflection.
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(faultyMap, null);
        assertThrows(NullPointerException.class, () -> faultyMap.get("anyKey"),
                "get should throw NullPointerException when internalMap is null");
    }

    @ParameterizedTest(name = "get({0}) → expected: {1} / exception: {2}")
    @MethodSource("provideBranchCoverageCases")
    void parameterizedBranchCoverage(Object key, Object expectedValue, Class<? extends Throwable> expectedException) {
        // Use a map that can store any Object key/value.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMapObjVal genericMap = new TestMapObjVal(internal);

        // Pre‑populate the map according to the test data.
        if ("existingKey".equals(key)) {
            genericMap.put("existingKey", "value1");
        } else if ("nullValueKey".equals(key)) {
            genericMap.put("nullValueKey", null);
        } else if (key == null) {
            genericMap.put(null, "nullKeyValue");
        } else if ("validKey".equals(key)) {
            // Insert a mismatched value type (Integer) for the later ClassCastException test.
            internal.put(genericMap.maskNullKey((String) key), 123);
        }

        if (expectedException != null) {
            assertThrows(expectedException, () -> genericMap.get(key));
        } else {
            assertEquals(expectedValue, genericMap.get(key));
        }
    }
}