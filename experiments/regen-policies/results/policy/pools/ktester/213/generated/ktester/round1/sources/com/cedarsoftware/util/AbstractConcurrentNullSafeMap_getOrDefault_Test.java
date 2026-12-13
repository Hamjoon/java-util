package com.cedarsoftware.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_getOrDefault_Test {

    private TestMap<String, String> stringMap;
    private TestMap<CharSequence, String> charSeqMap;
    private TestMap<String, List<String>> listMap;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestMap<K, V> extends AbstractConcurrentNullSafeMap<K, V> {
        TestMap() {
            super(new ConcurrentHashMap<>());
        }
    }

    /**
     * Helper holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {
        final Object key;
        final String defaultValue;
        final String expected;
        final String description;

        ArgumentsHolder(Object key, String defaultValue, String expected, String description) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        stringMap = new TestMap<>();
        charSeqMap = new TestMap<>();
        listMap = new TestMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        stringMap.clear();
        charSeqMap.clear();
        listMap.clear();
    }

    private static Stream<ArgumentsHolder> standardCasesProvider() {
        return Stream.of(
                new ArgumentsHolder("existingKey", "default", "valueForExistingKey",
                        "Key is present with a non‑null value."),
                new ArgumentsHolder("existingKeyWithNullValue", "default", null,
                        "Key is present but associated value is null."),
                new ArgumentsHolder("missingKey", "defaultValue", "defaultValue",
                        "Key is absent; default should be returned."),
                new ArgumentsHolder(null, "defaultForNullKey", "valueForNullKey",
                        "Null key is stored; should return stored value."),
                new ArgumentsHolder(null, null, null,
                        "Null key missing and default null; should return null.")
        );
    }

    @Test
    void getOrDefault_returnsExistingValue() {
        stringMap.put("key1", "value1");
        String result = stringMap.getOrDefault("key1", "default");
        assertEquals("value1", result, "Should return the stored value when the key exists");
    }

    @Test
    void getOrDefault_returnsDefaultWhenKeyMissing() {
        String result = stringMap.getOrDefault("missing", "default");
        assertEquals("default", result, "Should return the default value when the key is absent");
    }

    @Test
    void getOrDefault_handlesNullKeyPresent() {
        stringMap.put(null, "nullKeyValue");
        String result = stringMap.getOrDefault(null, "default");
        assertEquals("nullKeyValue", result, "Should correctly retrieve a value stored under a null key");
    }

    @Test
    void getOrDefault_returnsDefaultWhenNullKeyMissing() {
        String result = stringMap.getOrDefault(null, "default");
        assertEquals("default", result, "Should return default when null key is not present");
    }

    @Test
    void getOrDefault_returnsStoredNullValue() {
        stringMap.put("k", null);
        String result = stringMap.getOrDefault("k", "default");
        assertNull(result, "Should return the stored null value, not the default");
    }

    @Test
    void getOrDefault_returnsDefaultWhenKeyHasNoMappingAndDefaultIsNull() {
        String result = stringMap.getOrDefault("any", null);
        assertNull(result, "When default is null and key missing, result should be null");
    }

    @Test
    void getOrDefault_invalidKeyType_throwsClassCastException() {
        assertThrows(ClassCastException.class,
                () -> stringMap.getOrDefault(12345, "default"),
                "Supplying a key of the wrong type must propagate ClassCastException");
    }

    @Test
    void getOrDefault_mutableValue_returnsStoredInstance() {
        List<String> storedList = new ArrayList<>();
        storedList.add("element");
        listMap.put("mutableKey", storedList);

        List<String> defaultList = new ArrayList<>();
        List<String> result = listMap.getOrDefault("mutableKey", defaultList);
        assertSame(storedList, result, "Should return the exact stored mutable value, not the default");
    }

    @Test
    void getOrDefault_noSideEffect_doesNotInsertMissingKey() {
        assertEquals(0, stringMap.size(), "Pre‑condition: map should be empty");
        String result = stringMap.getOrDefault("absentKey", "defaultValue");
        assertEquals("defaultValue", result, "Returned value must be the supplied default");
        assertEquals(0, stringMap.size(), "Map size must remain unchanged after getOrDefault on missing key");
    }

    @Test
    void getOrDefault_keySubclass_acceptsSubclassKey() {
        CharSequence key = new StringBuilder("subKey").toString();
        charSeqMap.put(key, "valueForSubKey");
        String result = charSeqMap.getOrDefault(key, "default");
        assertEquals("valueForSubKey", result, "Should retrieve value for a key that is a subclass of the declared type");
    }

    @Test
    void getOrDefault_defaultIsSameAsStored_returnsStoredValue() {
        stringMap.put("dupKey", "storedValue");
        String result = stringMap.getOrDefault("dupKey", "storedValue");
        assertEquals("storedValue", result, "Should return the stored value even if it equals the default");
        assertTrue(stringMap.containsKey("dupKey"), "Map must still contain the key after getOrDefault");
    }

    @Test
    void getOrDefault_valueTypeMismatch_throwsClassCastException() throws Exception {
        // Insert a value of the wrong type directly into the internal map (bypassing generics).
        var internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ConcurrentMap<Object, Object> internalMap = (ConcurrentMap<Object, Object>) internalMapField.get(stringMap);

        // Mask the key as the implementation would do.
        Object maskedKey = stringMap.maskNullKey("keyWithWrongValueType");
        // Directly put an Integer value (wrong type).
        internalMap.put(maskedKey, 42);

        assertThrows(ClassCastException.class,
                () -> stringMap.getOrDefault("keyWithWrongValueType", "default"),
                "Retrieving a value of an incompatible type must throw ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("standardCasesProvider")
    void getOrDefault_standardScenarios(ArgumentsHolder args) {
        switch (args.description) {
            case "Key is present with a non‑null value." ->
                    stringMap.put("existingKey", "valueForExistingKey");
            case "Key is present but associated value is null." ->
                    stringMap.put("existingKeyWithNullValue", null);
            case "Null key is stored; should return stored value." ->
                    stringMap.put(null, "valueForNullKey");
        }
        String result = stringMap.getOrDefault(args.key, args.defaultValue);
        assertEquals(args.expected, result, "Result does not match expected for case: " + args.description);
    }
}