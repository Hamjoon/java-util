package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractConcurrentNullSafeMap_getOrDefault_Test {

    private TestMap<String, String> map;

    // Map<String, String>
    private TestMap<String, String> stringMap;

    // Map<CharSequence, String>
    private TestMap<CharSequence, String> charSeqMap;

    // Map<String, List<String>> – used only for the mutable‑value test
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
        // Clear the maps to avoid cross‑test contamination.
        stringMap.clear();
        charSeqMap.clear();
        listMap.clear();
    }

    private static Stream<ArgumentsHolder> standardCasesProvider() {
        return Stream.of(new ArgumentsHolder("existingKey", "default", "valueForExistingKey", "Key is present with a non‑null value."), new ArgumentsHolder("existingKeyWithNullValue", "default", null, "Key is present but associated value is null."), new ArgumentsHolder("missingKey", "defaultValue", "defaultValue", "Key is absent; default should be returned."), new ArgumentsHolder(null, "defaultForNullKey", "valueForNullKey", "Null key is stored; should return stored value."), new ArgumentsHolder(null, null, null, "Null key missing and default null; should return null."));
    }

    @Test
    void getOrDefault_returnsExistingValue() {
        // given
        stringMap.put("key1", "value1");
        // when
        String result = stringMap.getOrDefault("key1", "default");
        // then
        assertEquals("value1", result, "Should return the stored value when the key exists");
    }

    @Test
    void getOrDefault_returnsDefaultWhenKeyMissing() {
        // given: map is empty
        // when
        String result = stringMap.getOrDefault("missing", "default");
        // then
        assertEquals("default", result, "Should return the default value when the key is absent");
    }

    @Test
    void getOrDefault_handlesNullKeyPresent() {
        // given
        stringMap.put(null, "nullKeyValue");
        // when
        String result = stringMap.getOrDefault(null, "default");
        // then
        assertEquals("nullKeyValue", result, "Should correctly retrieve a value stored under a null key");
    }

    @Test
    void getOrDefault_returnsDefaultWhenNullKeyMissing() {
        // given: no entry for null key
        // when
        String result = stringMap.getOrDefault(null, "default");
        // then
        assertEquals("default", result, "Should return default when null key is not present");
    }

    @Test
    void getOrDefault_returnsStoredNullValue() {
        // given
        stringMap.put("k", null);
        // when
        String result = stringMap.getOrDefault("k", "default");
        // then
        assertNull(result, "Should return the stored null value, not the default");
    }

    @Test
    void getOrDefault_returnsDefaultWhenKeyHasNoMappingAndDefaultIsNull() {
        // given: map empty, default is null
        // when
        String result = stringMap.getOrDefault("any", null);
        // then
        assertNull(result, "When default is null and key missing, result should be null");
    }

    /**
     * Group: getOrDefault_invalidKeyType
     */
    @Test
    void getOrDefault_invalidKeyType_throwsClassCastException() {
        // The map is declared with K = String; passing an Integer should fail.
        assertThrows(ClassCastException.class, () -> stringMap.getOrDefault(12345, "default"), "Supplying a key of the wrong type must propagate ClassCastException");
    }

    /**
     * Group: getOrDefault_mutableValue
     */
    @Test
    void getOrDefault_mutableValue_returnsStoredInstance() {
        // given: a mutable list stored under "mutableKey"
        List<String> storedList = new ArrayList<>();
        storedList.add("element");
        listMap.put("mutableKey", storedList);
        // when: default is a *different* empty list instance
        List<String> defaultList = new ArrayList<>();
        List<String> result = listMap.getOrDefault("mutableKey", defaultList);
        // then: the stored list instance is returned (reference equality)
        assertSame(storedList, result, "Should return the exact stored mutable value, not the default");
    }

    /**
     * Group: getOrDefault_noSideEffect
     */
    @Test
    void getOrDefault_noSideEffect_doesNotInsertMissingKey() {
        // given: map is empty
        assertEquals(0, stringMap.size(), "Pre‑condition: map should be empty");
        // when: request a missing key with a default
        String result = stringMap.getOrDefault("absentKey", "defaultValue");
        // then: default is returned and map size unchanged
        assertEquals("defaultValue", result, "Returned value must be the supplied default");
        assertEquals(0, stringMap.size(), "Map size must remain unchanged after getOrDefault on missing key");
    }

    /**
     * Group: getOrDefault_keySubclass
     */
    @Test
    void getOrDefault_keySubclass_acceptsSubclassKey() {
        // Map is declared with CharSequence keys.
        // a String, subclass of CharSequence
        CharSequence key = new StringBuilder("subKey").toString();
        charSeqMap.put(key, "valueForSubKey");
        // when
        String result = charSeqMap.getOrDefault(key, "default");
        // then
        assertEquals("valueForSubKey", result, "Should retrieve value for a key that is a subclass of the declared type");
    }

    /**
     * Group: getOrDefault_defaultIsSameAsStored
     */
    @Test
    void getOrDefault_defaultIsSameAsStored_returnsStoredValue() {
        // given: map already contains the key with a value equal to the default
        stringMap.put("dupKey", "storedValue");
        // when
        String result = stringMap.getOrDefault("dupKey", "storedValue");
        // then
        assertEquals("storedValue", result, "Should return the stored value even if it equals the default");
        assertTrue(stringMap.containsKey("dupKey"), "Map must still contain the key after getOrDefault");
    }

    /**
     * Group: getOrDefault_valueTypeMismatch
     */
    @Test
    void getOrDefault_valueTypeMismatch_throwsClassCastException() throws Exception {
        // Insert a value of the wrong type directly into the internal map (bypassing generics).
        Field internalMapField = AbstractConcurrentNullSafeMap.class.getDeclaredField("internalMap");
        internalMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        var internalMap = (ConcurrentMap<Object, Object>) internalMapField.get(stringMap);
        // Mask the key as the implementation would do.
        Object maskedKey = stringMap.maskNullKey("keyWithWrongValueType");
        // Directly put an Integer value (wrong type) – no need to mask the value because maskNullValue expects a String.
        internalMap.put(maskedKey, 42);
        // when/then: retrieving the key should cause a ClassCastException when unmasking the value
        assertThrows(ClassCastException.class, () -> stringMap.getOrDefault("keyWithWrongValueType", "default"), "Retrieving a value of an incompatible type must throw ClassCastException");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("standardCasesProvider")
    void getOrDefault_standardScenarios(ArgumentsHolder args) {
        // Setup according to the description of each case.
        switch(args.description) {
            case "Key is present with a non‑null value." ->
                stringMap.put("existingKey", "valueForExistingKey");
            case "Key is present but associated value is null." ->
                stringMap.put("existingKeyWithNullValue", null);
            case "Null key is stored; should return stored value." ->
                stringMap.put(null, "valueForNullKey");
        }
        // Execute
        String result = stringMap.getOrDefault(args.key, args.defaultValue);
        // Verify
        assertEquals(args.expected, result, "Result does not match expected for case: " + args.description);
    }
}
