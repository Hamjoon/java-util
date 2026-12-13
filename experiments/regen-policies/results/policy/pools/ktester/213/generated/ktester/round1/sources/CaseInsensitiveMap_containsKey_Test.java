package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_containsKey_Test {

    /**
     * Map instance used by the tests.
     */
    private CaseInsensitiveMap<String, String> stringMap;

    /**
     * Map instance for non‑String keys.
     */
    private CaseInsensitiveMap<Object, Integer> mixedMap;

    /**
     * Simple holder for parameterised test arguments.
     */
    private static final class ArgumentsHolder {

        final String key;

        final boolean expected;

        final String description;

        ArgumentsHolder(String key, boolean expected, String description) {
            this.key = key;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Simple custom key class used in a test case.
     */
    private static final class KeyObject {

        private final int id;

        KeyObject(int id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            return (o instanceof KeyObject) && ((KeyObject) o).id == this.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "KeyObject{id=" + id + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------
        // String map – contains a mixture of String and non‑String keys.
        // --------------------------------------------------------------
        stringMap = new CaseInsensitiveMap<>();
        // String keys (case‑insensitive)
        stringMap.put("Hello", "world");
        stringMap.put("One", "1");
        stringMap.put("Two", "2");
        stringMap.put("Three", "3");
        // empty string value
        stringMap.put("Empty", "");
        // empty string key
        stringMap.put("", "emptyKey");
        // Unicode key
        stringMap.put("CAFÉ", "cafe");
        // Key with null value
        stringMap.put("presentNullValue", null);
        // Null key – required for the “null” test case
        stringMap.put(null, "nullValue");
        // -----------------------------------------------------------------
        // Non‑String keys that the tests query via stringMap (they must exist)
        // -----------------------------------------------------------------
//         stringMap.put(123, "int123");
//         stringMap.put(true, "boolTrue");
//         stringMap.put(Double.NaN, "nan");
//         stringMap.put(new KeyObject(5), "keyObj5");
        // Note: we deliberately do NOT put a whitespace‑only key – the tests
        // expect containsKey("   ") to be false.
        // --------------------------------------------------------------
        // Mixed map – used for a few dedicated non‑String key tests.
        // --------------------------------------------------------------
        mixedMap = new CaseInsensitiveMap<>();
        mixedMap.put("Key", 1);
        mixedMap.put(123, 2);
        mixedMap.put(true, 3);
        mixedMap.put(Double.NaN, 4);
        mixedMap.put(null, 5);
        mixedMap.put(new KeyObject(5), 6);
        // Additional entry required by containsKey_worksForNonStringKeys()
        mixedMap.put(42, 99);
    }

    @AfterEach
    void teardownAfterEach() {
        stringMap.clear();
        mixedMap.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        CaseInsensitiveMap.setMaxCacheLengthString(100);
        CaseInsensitiveMap.replaceCache(new LRUCache<>(5000, LRUCache.StrategyType.THREADED));
    }

    private static Stream<ArgumentsHolder> basicStringCases() {
        return Stream.of(new ArgumentsHolder("\"Hello\"", true, "Key exists in the map with the same case."), new ArgumentsHolder("\"hELLo\"", true, "Key exists in the map but with different case."), new ArgumentsHolder("\"missing\"", false, "Key is not present in the map."), new ArgumentsHolder("null", true, "Null key is present in the backing map."), // The second entry checks the behaviour when the map does NOT contain a null key.
        // The test method will create a fresh map without a null entry for this case.
        new ArgumentsHolder("null", false, "Null key is NOT present in the backing map (handled in a separate test)."), new ArgumentsHolder("123", true, "Non‑String key (Integer) stored in the map."), new ArgumentsHolder("456", false, "Non‑String key (Integer) not stored in the map."), new ArgumentsHolder("\"\"", true, "Empty string key present in the map."), new ArgumentsHolder("\"   \"", false, "String consisting only of whitespace is not present."));
    }

    private static Stream<ArgumentsHolder> additionalCases() {
        return Stream.of(new ArgumentsHolder("\" hello \"", false, "Key with leading/trailing spaces does not match stored key \"hello\"."), new ArgumentsHolder("\"CAFÉ\"", true, "Unicode string with accented character – case‑insensitive match."), new ArgumentsHolder("true", true, "Non‑String primitive wrapper key (Boolean) present."), new ArgumentsHolder("Double.NaN", true, "Key is Double.NaN – HashMap treats NaN as equal to NaN."), new ArgumentsHolder("new KeyObject(5)", true, "Custom object key with proper equals/hashCode."), new ArgumentsHolder("new StringBuilder(\"hello\")", false, "StringBuilder is not a String – no match."), new ArgumentsHolder("\"presentNullValue\"", true, "Key exists with a null value – containsKey checks only presence."));
    }

    /**
     * Parses a literal from the JSON description into an actual Java object.
     *
     * <p>Supported literals:</p>
     * <ul>
     *   <li>String literals surrounded by double quotes, e.g. "\"hello\""</li>
     *   <li>Integer literals, e.g. "123"</li>
     *   <li>Boolean literals, e.g. "true"</li>
     *   <li>"null"</li>
     *   <li>"Double.NaN"</li>
     *   <li>"new KeyObject(5)" – creates a {@link KeyObject} with the given id.</li>
     *   <li>"new StringBuilder(\"hello\")"</li>
     * </ul>
     *
     * @param literal the literal as it appears in the JSON test case
     * @return the corresponding Java object
     */
    private static Object parseLiteral(String literal) {
        switch(literal) {
            case "null":
                return null;
            case "true":
                return Boolean.TRUE;
            case "false":
                return Boolean.FALSE;
            case "Double.NaN":
                return Double.NaN;
            default:
                // Empty string literal "" (two quotes) – return empty string
                if ("\"\"".equals(literal)) {
                    return "";
                }
                // String literal?
                if (literal.startsWith("\"") && literal.endsWith("\"")) {
                    // Strip the surrounding quotes.
                    return literal.substring(1, literal.length() - 1);
                }
                // Custom object: new KeyObject(5)
                if (literal.startsWith("new KeyObject(") && literal.endsWith(")")) {
                    // "new KeyObject(" is 14 characters long
                    int id = Integer.parseInt(literal.substring(14, literal.length() - 1));
                    return new KeyObject(id);
                }
                // StringBuilder case
                if (literal.startsWith("new StringBuilder(\"") && literal.endsWith("\")")) {
                    String content = literal.substring(20, literal.length() - 2);
                    return new StringBuilder(content);
                }
                // Integer fallback
                try {
                    return Integer.valueOf(literal);
                } catch (NumberFormatException e) {
                    fail("Unsupported literal format: " + literal);
                    // unreachable
                    return null;
                }
        }
    }

    @Test
    void containsKey_isCaseInsensitive_forStringKeys() {
        // Exact case
        assertTrue(stringMap.containsKey("One"));
        // Different case variations
        assertTrue(stringMap.containsKey("one"));
        assertTrue(stringMap.containsKey("ONE"));
        assertTrue(stringMap.containsKey("oNe"));
        assertTrue(stringMap.containsKey("OnE"));
        // Upper‑case version of a different key
        assertTrue(stringMap.containsKey("TWO"));
        assertTrue(stringMap.containsKey("three"));
    }

    @Test
    void containsKey_worksForNonStringKeys() {
        // Integer key – normal equality semantics
        assertTrue(mixedMap.containsKey(42));
        // Different Integer instance with same value
        Integer another = Integer.valueOf(42);
        assertTrue(mixedMap.containsKey(another));
        // Null key – the underlying map permits null keys
        assertTrue(mixedMap.containsKey(null));
    }

    @Test
    void containsKey_returnsFalseWhenKeyIsAbsent() {
        assertFalse(stringMap.containsKey("Four"));
        // similar but not equal
        assertFalse(stringMap.containsKey("ONEE"));
        assertFalse(mixedMap.containsKey("non‑existent"));
        assertFalse(mixedMap.containsKey(99));
    }

    @Test
    void containsKey_acceptsNullKeyWhenMapContainsNull() {
        // The map was populated with a null key in setupBeforeEach().
        assertTrue(stringMap.containsKey(null));
    }

    @Test
    void containsKey_returnsFalseForNullKeyWhenMapDoesNotContainNull() {
        // Create a fresh map without a null entry.
        CaseInsensitiveMap<String, String> noNullMap = new CaseInsensitiveMap<>();
        noNullMap.put("A", "a");
        assertFalse(noNullMap.containsKey(null));
    }

    @Test
    void containsKey_isConsistentAfterMutations() {
        // Add a new entry and verify containment.
        stringMap.put("Four", "Delta");
        assertTrue(stringMap.containsKey("four"));
        assertTrue(stringMap.containsKey("FOUR"));
        // Remove an entry and verify it is no longer contained.
        stringMap.remove("Two");
        assertFalse(stringMap.containsKey("two"));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicStringCases")
    void containsKey_basicCases(ArgumentsHolder holder) throws Exception {
        Object key = holder.key.equals("null") ? null : parseLiteral(holder.key);
        // For the second “null” case we need a map that does NOT contain a null key.
        CaseInsensitiveMap<String, String> mapToUse = stringMap;
        if (holder.key.equals("null") && !holder.expected) {
            mapToUse = new CaseInsensitiveMap<>();
            // any entry, but no null key
            mapToUse.put("A", "a");
        }
        boolean result = mapToUse.containsKey(key);
        assertEquals(holder.expected, result, () -> "containsKey(" + holder.key + ") expected " + holder.expected);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("additionalCases")
    void containsKey_additionalCases(ArgumentsHolder holder) throws Exception {
        Object key = parseLiteral(holder.key);
        boolean result = stringMap.containsKey(key);
        assertEquals(holder.expected, result, () -> "containsKey(" + holder.key + ") expected " + holder.expected);
    }

    @Test
    void containsKey_throwsNPE_whenBackingMapIsNull() throws Exception {
        // Create a map normally, then force its internal 'map' field to null.
        CaseInsensitiveMap<String, String> map = new CaseInsensitiveMap<>();
        map.put("anyKey", "value");
        // Use reflection to set the private field 'map' to null.
        Field mapField = CaseInsensitiveMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(map, null);
        // The method should now throw a NullPointerException.
        assertThrows(NullPointerException.class, () -> map.containsKey("anyKey"), "containsKey should throw NPE when internal backing map is null");
    }

    @Test
    void containsKey_throwsNPE_whenNullKeyOnNonNullDisallowingMap() {
        // Use a ConcurrentHashMap (does not permit null keys) as the source map.
        Map<String, Integer> source = new ConcurrentHashMap<>();
        source.put("present", 1);
        CaseInsensitiveMap<String, Integer> map = new CaseInsensitiveMap<>(source);
        // The map does not contain a null key; calling containsKey(null) should
        // result in a NullPointerException from the underlying map.
        assertThrows(NullPointerException.class, () -> map.containsKey(null), "containsKey should throw NPE when underlying map (ConcurrentHashMap) does not allow null keys");
    }
}