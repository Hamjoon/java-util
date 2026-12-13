package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Hashtable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_putIfAbsent_Test {

    /**
     * Map used for the String‑key (case‑insensitive) tests.
     */
    private CaseInsensitiveMap<String, String> ciMap;

    /**
     * Map used for the non‑String‑key tests.
     */
    private CaseInsensitiveMap<Object, String> nonStringMap;

    /* --------------------------------------------------------------
     *  Helper class for parameterized arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Object key;

        final Object value;

        final Object expectedReturn;

        final String description;

        ArgumentsHolder(Object key, Object value, Object expectedReturn, String description) {
            this.key = key;
            this.value = value;
            this.expectedReturn = expectedReturn;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test – default backing map is a LinkedHashMap.
        ciMap = new CaseInsensitiveMap<>();
        ciMap.put("Alpha", "A");
        ciMap.put("Beta", "B");
        nonStringMap = new CaseInsensitiveMap<>();
        nonStringMap.put(1, "one");
        nonStringMap.put(true, "bool");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache to its default value so other test classes are not affected.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Data provider for String‑key cases (including case‑insensitivity and null handling).
     */
    private static Stream<ArgumentsHolder> stringKeyCases() {
        return Stream.of(new ArgumentsHolder("Apple", "Fruit", null, "Inserts a new entry when the normalized key does not exist."), new ArgumentsHolder("Apple", "Green", null, "Attempts to insert a value for a key that already exists (case‑insensitively)."), new ArgumentsHolder("aPPle", "Red", null, "Provides a key with a different case to verify case‑insensitive lookup."), new ArgumentsHolder(null, "Nothing", null, "Passes a null key; should behave like a normal map (LinkedHashMap permits null)."));
    }

    /**
     * Data provider for non‑String key cases.
     */
    private static Stream<ArgumentsHolder> nonStringKeyCases() {
        return Stream.of(new ArgumentsHolder(123, "Number", null, "Inserts a mapping where the key is not a String (Integer)."), new ArgumentsHolder(123, "Another", "Number", "Attempts to insert a second value for the same non‑String key."));
    }

    @Test
    void putIfAbsentAddsNewStringKeyAndReturnsNull() {
        // GIVEN a key that is not yet present (different from existing keys)
        String newKey = "Gamma";
        // WHEN putIfAbsent is invoked
        String previous = ciMap.putIfAbsent(newKey, "C");
        // THEN the method returns null and the entry is added
        assertNull(previous, "Expected null because the key was absent");
        assertEquals("C", ciMap.get(newKey), "The new value should be stored");
    }

    @Test
    void putIfAbsentDoesNotOverwriteExistingStringKey_IrrespectiveOfCase() {
        // GIVEN a key that already exists but with a different case
        // same logical key as "Alpha"
        String existingKeyDifferentCase = "alpha";
        // WHEN putIfAbsent is invoked with a new value
        String previous = ciMap.putIfAbsent(existingKeyDifferentCase, "NEW");
        // THEN the original value is returned and the map is unchanged
        assertEquals("A", previous, "Expected the original value for the existing key");
        assertEquals("A", ciMap.get("Alpha"), "Original value must remain unchanged");
        assertEquals("A", ciMap.get(existingKeyDifferentCase), "Case‑insensitive lookup must still return the original value");
    }

    @Test
    void putIfAbsentWorksWithNonStringKey() {
        // GIVEN a non‑String key that is not present
        Integer newKey = 42;
        // WHEN putIfAbsent is called
        String previous = nonStringMap.putIfAbsent(newKey, "forty‑two");
        // THEN it behaves like a normal map: returns null and stores the value
        assertNull(previous);
        // NOTE: the literal contains a non‑breaking hyphen, so we assert the same value.
        assertEquals("forty‑two", nonStringMap.get(newKey));
    }

    @Test
    void putIfAbsentDoesNotReplaceExistingNonStringKey() {
        // GIVEN an existing non‑String key
        // already maps to "one"
        Integer existingKey = 1;
        // WHEN putIfAbsent is called with a different value
        String previous = nonStringMap.putIfAbsent(existingKey, "ONE");
        // THEN the original value is returned and the map is unchanged
        assertEquals("one", previous);
        assertEquals("one", nonStringMap.get(existingKey));
    }

    @Test
    void putIfAbsentAcceptsNullKey() {
        // GIVEN a map that does not yet contain a null key
        assertNull(ciMap.get(null));
        // WHEN we putIfAbsent with a null key
        String previous = ciMap.putIfAbsent(null, "nullValue");
        // THEN null is returned and the entry is added
        assertNull(previous);
        assertEquals("nullValue", ciMap.get(null));
    }

    @Test
    void putIfAbsentDoesNotReplaceExistingNullKey() {
        // GIVEN a null key already present
        ciMap.putIfAbsent(null, "first");
        assertEquals("first", ciMap.get(null));
        // WHEN we try to putIfAbsent the same null key with a different value
        String previous = ciMap.putIfAbsent(null, "second");
        // THEN the original value is returned and the map remains unchanged
        assertEquals("first", previous);
        assertEquals("first", ciMap.get(null));
    }

    @Test
    void putIfAbsentAcceptsNullValueForNewKey() {
        // Insert a null value for a brand‑new key.
        String previous = ciMap.putIfAbsent("Banana", null);
        assertNull(previous, "First insertion of a new key should return null");
        assertTrue(ciMap.containsKey("Banana"));
        assertNull(ciMap.get("Banana"), "The stored value must be null");
    }

    @Test
    void putIfAbsentDoesNotOverwriteExistingNullValue() {
        // First store a null value.
        ciMap.putIfAbsent("Banana", null);
        // Attempt to store a non‑null value for the same key.
        String previous = ciMap.putIfAbsent("Banana", "Yellow");
        // The previous value is null, but the map must keep the original null.
        assertNull(previous, "Existing null value should be returned");
        assertNull(ciMap.get("Banana"), "The original null value must remain unchanged");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("stringKeyCases")
    void putIfAbsent_StringKeyScenarios(ArgumentsHolder args) {
        // GIVEN a fresh map with no pre‑existing entry for the test key
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        // WHEN putIfAbsent is invoked
        String returned = map.putIfAbsent((String) args.key, (String) args.value);
        // THEN the returned value matches the expectation
        assertEquals(args.expectedReturn, returned, "Returned value does not match expectation for key: " + args.key);
        // AND the map contains the correct entry (null value is allowed)
        assertTrue(map.containsKey(args.key), "Map should contain the key after putIfAbsent");
        assertEquals(args.value, map.get(args.key), "Stored value should match the supplied value (or null).");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nonStringKeyCases")
    void putIfAbsent_NonStringKeyScenarios(ArgumentsHolder args) {
        CaseInsensitiveMap<Object, String> map = new CaseInsensitiveMap<>();
        // Pre‑populate the map for the second case
        if (args.expectedReturn != null) {
            map.put(args.key, (String) args.expectedReturn);
        }
        String returned = map.putIfAbsent(args.key, (String) args.value);
        assertEquals(args.expectedReturn, returned, "Returned value does not match expectation for non‑String key: " + args.key);
        // Verify stored value
        String expectedStored = args.expectedReturn != null ? (String) args.expectedReturn : (String) args.value;
        assertEquals(expectedStored, map.get(args.key), "Stored value must remain unchanged when key already exists.");
    }

    @Test
    void putIfAbsent_nullKeyConcurrentMap_throwsNPE() {
        // Backing map that does NOT allow null keys.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.putIfAbsent(null, "SomeValue"), "ConcurrentHashMap should reject a null key with NPE");
    }

    @Test
    void putIfAbsent_nullValueConcurrentMap_throwsNPE() {
        // Backing map that does NOT allow null values.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.putIfAbsent("Key", null), "ConcurrentHashMap should reject a null value with NPE");
    }

    @Test
    void putIfAbsent_nullKeyHashtable_throwsNPE() {
        // Hashtable rejects null keys.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.putIfAbsent(null, "Value"), "Hashtable should reject a null key with NPE");
    }

    @Test
    void putIfAbsent_nullValueHashtable_throwsNPE() {
        // Hashtable rejects null values.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>(new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.putIfAbsent("Key", null), "Hashtable should reject a null value with NPE");
    }
}
