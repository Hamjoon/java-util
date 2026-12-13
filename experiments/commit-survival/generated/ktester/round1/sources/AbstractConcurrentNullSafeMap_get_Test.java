package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_get_Test {

    private TestMap map;

    /**
     * Simple concrete implementation for {@code <String,String>} maps.
     */
    private static final class TestMap extends AbstractConcurrentNullSafeMap<String, String> {

        TestMap(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Concrete implementation for maps with arbitrary key type and {@code Object} values.
     */
    private static final class TestMapObjKeyVal extends AbstractConcurrentNullSafeMap<Object, Object> {

        TestMapObjKeyVal(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Concrete implementation for maps with {@code String} keys but {@code Object} values.
     */
    private static final class TestMapObjVal extends AbstractConcurrentNullSafeMap<String, Object> {

        TestMapObjVal(ConcurrentMap<Object, Object> internalMap) {
            super(internalMap);
        }
    }

    /**
     * Helper key class whose {@code equals} is based on an {@code id} field.
     */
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

    private static Stream<Arguments> provideBranchCoverageCases() {
        return Stream.of(// normal case
        Arguments.of("existingKey", "value1", null), // stored null value
        Arguments.of("nullValueKey", null, null), // absent key
        Arguments.of("missingKey", null, null), // null key with value
        Arguments.of(null, "nullKeyValue", null), // wrong key type
        Arguments.of(12345, null, ClassCastException.class));
    }

    @Test
    void getReturnsValueForExistingKey() {
        // given
        String key = "key1";
        String value = "value1";
        map.put(key, value);
        // when
        String result = map.get(key);
        // then
        assertEquals(value, result, "get should return the value previously put for the key");
    }

    @Test
    void getReturnsNullWhenKeyIsAbsent() {
        // given
        String missingKey = "doesNotExist";
        // when
        String result = map.get(missingKey);
        // then
        assertNull(result, "get should return null for a key that is not present");
    }

    @Test
    void getHandlesNullKeyAndNullValue() {
        // given
        map.put(null, null);
        // when
        String result = map.get(null);
        // then
        assertNull(result, "get should correctly return null when both key and value are null");
    }

    @Test
    void getHandlesNullValueForNonNullKey() {
        // given
        String key = "keyWithNullValue";
        map.put(key, null);
        // when
        String result = map.get(key);
        // then
        assertNull(result, "get should return null when the stored value is null");
    }

    @Test
    void getReturnsNullWhenValueIsNull() {
        // key exists but the associated value is null
        map.put("nullValueKey", null);
        assertNull(map.get("nullValueKey"), "get should return null for a key whose value is null");
    }

    @Test
    void getReturnsValueForNullKey() {
        // store a non‑null value under a null key
        map.put(null, "nullKeyValue");
        assertEquals("nullKeyValue", map.get(null), "get should retrieve the value stored for a null key");
    }

    @Test
    void getReturnsNullWhenNullKeyAbsent() {
        // map does NOT contain a mapping for null
        assertNull(map.get(null), "get should return null when no entry exists for a null key");
    }

    @Test
    void getThrowsClassCastExceptionForWrongKeyType() {
        // The map expects a String key; passing an Integer should cause a ClassCastException
        assertThrows(ClassCastException.class, () -> map.get(12345), "get should propagate ClassCastException when key type is incompatible");
    }

    @Test
    void getFindsValueWhenKeyIsEqualButNotIdentical() {
        // Use a map that accepts Object keys
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMapObjKeyVal objMap = new TestMapObjKeyVal(internal);
        MyKey storedKey = new MyKey(1);
        objMap.put(storedKey, "valueForEqualKey");
        // Different instance but equals() returns true
        MyKey lookupKey = new MyKey(1);
        assertEquals("valueForEqualKey", objMap.get(lookupKey), "get should locate the entry using equals() semantics, not object identity");
    }

    @Test
    void getReturnsIntegerValueWhenMapIsTypedToObject() {
        // Map typed to Object values; store an Integer and retrieve it.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMapObjVal objValMap = new TestMapObjVal(internal);
        objValMap.put("numericKey", 42);
        assertEquals(42, objValMap.get("numericKey"), "get should return the stored Integer value unchanged");
    }

    @Test
    void getThrowsClassCastExceptionWhenStoredValueTypeDiffersFromGeneric() {
        // Map declared as <String,String> but we sneak an Integer into the internal map.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMap stringMap = new TestMap(internal);
        // Bypass the type‑safe put() by inserting directly into the internal map.
        // raw Integer
        internal.put(stringMap.maskNullKey("validKey"), 99);
        // Retrieval should attempt to cast Integer to String and fail.
        assertThrows(ClassCastException.class, () -> stringMap.get("validKey"), "get should throw ClassCastException when the stored value cannot be cast to V");
    }

    @Test
    void getThrowsNullPointerExceptionWhenInternalMapIsNull() throws Exception {
        // Create a normal map first.
        ConcurrentMap<Object, Object> internal = new ConcurrentHashMap<>();
        TestMap faultyMap = new TestMap(internal);
        // Use reflection to nullify the final field `internalMap`.
        Field field = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        field.setAccessible(true);
        field.set(faultyMap, null);
        // Any call to get() should now throw NPE because internalMap is null.
        assertThrows(NullPointerException.class, () -> faultyMap.get("anyKey"), "get should throw NullPointerException when internalMap is null");
    }

    @ParameterizedTest(name = "get({0}) → expected: {1} / exception: {2}")
    @MethodSource("provideBranchCoverageCases")
    void parameterizedBranchCoverage(Object key, Object expectedValue, Class<? extends Throwable> expectedException) {
        // Set up a map that can store any Object key/value to avoid compile‑time issues.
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
            // For the value‑type‑mismatch test (handled separately), we insert an Integer.
            internal.put(genericMap.maskNullKey((String) key), 123);
        }
        if (expectedException != null) {
            assertThrows(expectedException, () -> genericMap.get(key));
        } else {
            assertEquals(expectedValue, genericMap.get(key));
        }
    }
}
