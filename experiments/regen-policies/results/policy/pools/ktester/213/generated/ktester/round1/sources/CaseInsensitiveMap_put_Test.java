package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_put_Test {

    /**
     * Map used for the String‑key tests (default backing LinkedHashMap).
     */
    private CaseInsensitiveMap<String, String> stringMap;

    /**
     * Map used for the non‑String‑key tests.
     */
    private CaseInsensitiveMap<Object, String> mixedMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test – guarantees isolation.
        stringMap = new CaseInsensitiveMap<>();
        mixedMap = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache to its default values so that other test classes are not affected.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    /**
     * Provides test data for normal {@code put} operations.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the map instance to use (String‑key map or mixed map)</li>
     *   <li>key to put (may be null)</li>
     *   <li>value to put (may be null)</li>
     *   <li>expected return value from {@code put}</li>
     *   <li>description for readability</li>
     * </ul>
     */
    private static Stream<Arguments> normalPutProvider() {
        return Stream.of(// null key, non‑null value
        Arguments.of("stringMap", null, "nullKeyValue", null, "Putting a null key should store the entry under a null key and return null on first insertion."), // first insertion of a normal String key
        Arguments.of("stringMap", "Test", "first", null, "First insertion of a String key – no previous mapping, returns null."), // second insertion with different case
        Arguments.of("stringMap", "TEST", "second", "first", "Inserting a key that differs only in case – returns previous value \"first\"."), // non‑String Integer key – first insertion
        Arguments.of("mixedMap", 42, "answer", null, "Putting a non‑String Integer key – returns null because key was absent."), // non‑String Integer key – replacement
        Arguments.of("mixedMap", 42, "newAnswer", "answer", "Replacing the value for an existing Integer key – returns previous value."), // empty string key – first insertion
        Arguments.of("stringMap", "", "empty", null, "First insertion with an empty string key – returns null."), // empty string key – replacement
        Arguments.of("stringMap", "", "second", "empty", "Second insertion with same empty string key – returns previous value."), // mixed‑case string key – first insertion
        Arguments.of("stringMap", "MixedCase", "mixed", null, "First insertion of a mixed‑case string key – returns null."), // same key different case – replacement
        Arguments.of("stringMap", "mixedcase", "newMixed", "mixed", "Inserting a key that differs only in case – returns previous value."), // Boolean key – first insertion
        Arguments.of("mixedMap", true, "bool", null, "First insertion with a Boolean key – returns null."), // Boolean key – replacement
        Arguments.of("mixedMap", true, "bool2", "bool", "Replacing the value for an existing Boolean key – returns previous value."), // key with null value – first insertion
        Arguments.of("stringMap", "NullValueKey", null, null, "Putting a key with a null value for the first time – returns null."), // same key, now non‑null value – replacement (previous value was null)
        Arguments.of("stringMap", "NullValueKey", "nowNotNull", null, "Replacing a previously stored null value – returns null because previous value was null."), // both key and value null – first insertion
        Arguments.of("stringMap", null, null, null, "First insertion where both key and value are null – returns null."), // null key, non‑null value again – replacement (previous value was null)
        Arguments.of("stringMap", null, "again", null, "Replacing the value for an existing null key – previous value was null, so returns null."));
    }

    /**
     * Helper that injects a custom backing {@code Map} into a {@link CaseInsensitiveMap}
     * instance via reflection.
     */
    private static void setBackingMap(CaseInsensitiveMap<?, ?> target, Map<?, ?> backing) {
        try {
            Field f = CaseInsensitiveMap.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(target, backing);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set backing map via reflection", e);
        }
    }

    @Test
    void put_ShouldStoreValueAndBeCaseInsensitive_ForStringKeys() {
        // given
        String keyUpper = "TeStKeY";
        String keyLower = "testkey";
        // when
        String previous = stringMap.put(keyUpper, "first");
        String replaced = stringMap.put(keyLower, "second");
        // then
        assertNull(previous, "First insertion should return null (no previous mapping)");
        assertEquals("first", replaced, "Second insertion with a case‑insensitive key should return the previous value");
        assertEquals("second", stringMap.get(keyUpper), "Retrieval with original case must reflect the latest value");
        assertEquals("second", stringMap.get(keyLower), "Retrieval with different case must reflect the latest value");
    }

    @Test
    void put_ShouldPreserveOriginalKeyCase_InEntrySet() {
        // given
        stringMap.put("MiXeD", "value1");
        // when
        Map.Entry<String, String> entry = stringMap.entrySet().iterator().next();
        // then
        assertEquals("MiXeD", entry.getKey(), "The entry key should retain the original case used on insertion");
        assertEquals("value1", entry.getValue());
    }

    @Test
    void put_ShouldHandleNonStringKeys_Normally() {
        // given
        Object intKey = 42;
        Object objKey = new Object();
        // when
        mixedMap.put(intKey, "intValue");
        mixedMap.put(objKey, "objValue");
        // then
        assertEquals("intValue", mixedMap.get(intKey));
        assertEquals("objValue", mixedMap.get(objKey));
        // Ensure case‑insensitivity does not affect non‑String keys
        assertNull(mixedMap.get("42"));
    }

    @Test
    void put_ShouldAllowNullKey() {
        // given
        // (null key is allowed – the underlying LinkedHashMap permits it)
        // when
        String previous = stringMap.put(null, "nullValue");
        String retrieved = stringMap.get(null);
        // then
        assertNull(previous, "First insertion of a null key should return null");
        assertEquals("nullValue", retrieved, "Value stored under a null key must be retrievable with null");
    }

    @Test
    void put_ShouldReturnPreviousValue_ForExistingKey() {
        // given
        stringMap.put("Key", "first");
        // when
        String previous = stringMap.put("Key", "second");
        // then
        assertEquals("first", previous, "put should return the previous value associated with the key");
        assertEquals("second", stringMap.get("key"), "Subsequent get must return the new value");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("normalPutProvider")
    void put_NormalBehaviour(String mapIdentifier, Object key, String value, String expectedReturn, String _desc) {
        // Resolve the correct map instance based on the identifier.
        @SuppressWarnings("unchecked")
        Map<Object, String> map = "stringMap".equals(mapIdentifier) ? (Map) stringMap : (Map) mixedMap;
        // Perform the put operation.
        String actualReturn = map.put(key, value);
        // Verify the returned value.
        assertEquals(expectedReturn, actualReturn, "Returned value from put() does not match expectation.");
        // Verify that the map now contains the expected mapping (case‑insensitive for String keys).
        if (key instanceof String) {
            // Retrieval should succeed regardless of case.
            assertEquals(value, map.get(((String) key).toUpperCase()), "Value should be retrievable with upper‑case key.");
            assertEquals(value, map.get(((String) key).toLowerCase()), "Value should be retrievable with lower‑case key.");
        } else {
            // Non‑String keys are retrieved exactly as stored.
            assertEquals(value, map.get(key), "Value should be retrievable with the original non‑String key.");
        }
    }

    @Test
    void put_ShouldThrow_NullPointerException_WhenBackingMapIsHashtable_AndKeyIsNull() {
        // Hashtable does not permit null keys.
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        setBackingMap(map, new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.put(null, "any"), "Hashtable should throw NPE for null key");
    }

    @Test
    void put_ShouldThrow_NullPointerException_WhenBackingMapIsConcurrentHashMap_AndValueIsNull() {
        // ConcurrentHashMap rejects null values.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        setBackingMap(map, new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.put("someKey", null), "ConcurrentHashMap should throw NPE for null value");
    }

    @Test
    void put_ShouldThrow_UnsupportedOperationException_WhenBackingMapIsUnmodifiable() {
        // Unmodifiable map throws UOE on any mutation.
        Map<String, String> source = new HashMap<>();
        source.put("a", "1");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(source);
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        setBackingMap(map, unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.put("immutableKey", "value"), "Unmodifiable map should throw UOE on put");
    }

    @Test
    void put_ShouldThrow_ClassCastException_WhenGenericTypeIsString_ButNonStringKeyProvided() {
        // Create a raw map, then cast to the generic type to bypass compile‑time checks.
        @SuppressWarnings("unchecked")
        CaseInsensitiveMap<String, String> map = (CaseInsensitiveMap<String, String>) (CaseInsensitiveMap) new CaseInsensitiveMap<>();
        // The internal convertKey method expects a String; passing an Integer should cause a ClassCastException.
        assertThrows(ClassCastException.class, () -> map.put((String) (Object) 12345, "value"), "Providing a non‑String key to a String‑typed map should result in ClassCastException");
    }
}
