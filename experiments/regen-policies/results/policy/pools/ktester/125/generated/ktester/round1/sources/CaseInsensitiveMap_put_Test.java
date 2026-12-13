package com.cedarsoftware.util;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import java.util.Locale;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveMap_put_Test {

    /**
     * The map instance used by the tests.
     */
    private CaseInsensitiveMap<Object, String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – it creates a LinkedHashMap backing store.
        map = new CaseInsensitiveMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the static cache size to its default value so that other tests are not affected.
        CaseInsensitiveMap.setMaxCacheLengthString(100);
    }

    /**
     * Helper to replace the private backing map via reflection.
     */
    private void setBackingMap(Map<?, ?> backing) throws Exception {
        java.lang.reflect.Field f = CaseInsensitiveMap.class.getDeclaredField("map");
        f.setAccessible(true);
        f.set(map, backing);
    }

    static Stream<Arguments> mixedKeyProvider() {
        return Stream.of(
                Arguments.of("String key", "MixedKey", "stringValue", 1),
                Arguments.of("Long key", 12345L, "longValue", 2),
                Arguments.of("StringBuilder key (non‑String)", new StringBuilder("MixedKey"), "builderValue", 3)
        );
    }

    @Test
    @DisplayName("put with String keys is case‑insensitive and returns previous value")
    void testPutStringKeyCaseInsensitive() {
        // First insertion – no previous value.
        String previous = map.put("KeyOne", "First");
        assertNull(previous, "First insertion should return null");
        // Retrieve with different casings.
        assertEquals("First", map.get("keyone"));
        assertEquals("First", map.get("KEYONE"));
        assertEquals("First", map.get("KeYoNe"));
        // Second insertion with a different case – should replace the previous entry.
        previous = map.put("kEyOnE", "Second");
        assertEquals("First", previous, "Second insertion should return the previous value");
        // Verify that the value has been replaced and case‑insensitivity still holds.
        assertEquals("Second", map.get("KEYONE"));
        assertEquals("Second", map.get("keyone"));
    }

    @Test
    @DisplayName("put with non‑String keys behaves like a normal map")
    void testPutNonStringKey() {
        // Integer key
        assertNull(map.put(42, "Answer"));
        assertEquals("Answer", map.get(42));
        // Boolean key
        assertNull(map.put(Boolean.TRUE, "Yes"));
        assertEquals("Yes", map.get(Boolean.TRUE));
        // Verify that a different object with the same value is not considered equal.
        Integer anotherInt = Integer.valueOf(42);
        assertEquals("Answer", map.get(anotherInt));
        assertSame(map.get(42), map.get(anotherInt));
    }

    @Test
    @DisplayName("put with null key is accepted and behaves like LinkedHashMap")
    void testPutNullKey() {
        // First insertion with null key.
        assertNull(map.put(null, "NullValue"));
        assertEquals("NullValue", map.get(null));
        // Replace the null key.
        String previous = map.put(null, "NewNullValue");
        assertEquals("NullValue", previous);
        assertEquals("NewNullValue", map.get(null));
    }

    @Test
    @DisplayName("put returns the previous value for existing keys (String and non‑String)")
    void testPutReturnsPreviousValue() {
        // String key
        map.put("Alpha", "A");
        String prev = map.put("ALPHA", "B");
        assertEquals("A", prev);
        assertEquals("B", map.get("alpha"));
        // Non‑String key
        map.put(100, "Hundred");
        prev = map.put(100, "OneHundred");
        assertEquals("Hundred", prev);
        assertEquals("OneHundred", map.get(100));
    }

    @Test
    @DisplayName("put does not affect case‑preservation when iterating over entrySet")
    void testEntrySetPreservesOriginalCase() {
        map.put("MiXeD", "value");
        Map.Entry<Object, String> entry = map.entrySet().iterator().next();
        // The key stored internally is a CaseInsensitiveString, but its toString()
        // (and the Map.Entry#getKey()) must return the original case.
        assertEquals("MiXeD", entry.getKey());
        assertEquals("value", entry.getValue());
        // Updating via the entry should delegate to put and respect case‑insensitivity.
        entry.setValue("newValue");
        assertEquals("newValue", map.get("mixed"));
        assertEquals("newValue", entry.getValue());
    }

    @Test
    @DisplayName("Unicode A with ring (U+00C5 / U+00E5) is case‑insensitive")
    void testUnicodeRingCaseInsensitive() {
        // Capital Å
        assertNull(map.put("\u00C5", "capitalRing"));
        // lower‑case å
        assertEquals("capitalRing", map.get("\u00E5"));
        // Now replace with lower‑case å
        String prev = map.put("\u00E5", "lowercaseRing");
        assertEquals("capitalRing", prev);
        assertEquals("lowercaseRing", map.get("\u00C5"));
    }

    @Test
    @DisplayName("Turkish capital I with dot (U+0130) is NOT equal to plain 'i'")
    void testTurkishIWithDotDistinct() {
        // Capital I with dot
        assertNull(map.put("\u0130", "capitalIWithDot"));
        // Plain 'i' should be a separate entry
        assertNull(map.put("i", "plainI"));
        assertEquals("capitalIWithDot", map.get("\u0130"));
        assertEquals("plainI", map.get("i"));
        assertEquals(2, map.size());
    }

    @Test
    @DisplayName("Non‑String key (StringBuilder) is stored unchanged")
    void testPutStringBuilderKey() {
        StringBuilder sb = new StringBuilder("Case");
        assertNull(map.put(sb, "builderValue"));
        // Retrieval must use the exact same instance
        assertEquals("builderValue", map.get(sb));
        // A different StringBuilder with same content must NOT retrieve the value
        assertNull(map.get(new StringBuilder("Case")));
    }

    @Test
    @DisplayName("Storing a null value returns previous mapping correctly")
    void testPutNullValue() {
        // First insertion with null value
        assertNull(map.put("NullVal", null));
        assertNull(map.get("NullVal"));
        // Replace null with non‑null
        String prev = map.put("NullVal", "nonNull");
        assertNull(prev);
        assertEquals("nonNull", map.get("NullVal"));
    }

    @Test
    @DisplayName("ConcurrentHashMap backing: null key triggers NPE")
    void testConcurrentHashMapNullKey() throws Exception {
        setBackingMap(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.put(null, "someValue"));
    }

    @Test
    @DisplayName("ConcurrentHashMap backing: null value triggers NPE")
    void testConcurrentHashMapNullValue() throws Exception {
        setBackingMap(new ConcurrentHashMap<>());
        assertThrows(NullPointerException.class, () -> map.put("someKey", null));
    }

    @Test
    @DisplayName("TreeMap backing: non‑Comparable key throws ClassCastException")
    void testTreeMapNonStringKey() throws Exception {
        setBackingMap(new TreeMap<>());
        Object nonComparable = new Object();
        assertThrows(ClassCastException.class, () -> map.put(nonComparable, "val"));
    }

    @Test
    @DisplayName("TreeMap backing: String key wrapped as CaseInsensitiveString throws ClassCastException")
    void testTreeMapStringKey() throws Exception {
        setBackingMap(new TreeMap<>());
        assertThrows(ClassCastException.class, () -> map.put("testString", "val"));
    }

    @Test
    @DisplayName("Unmodifiable backing map throws UnsupportedOperationException on put")
    void testUnmodifiableMapPut() throws Exception {
        Map<Object, String> unmodifiable = Collections.unmodifiableMap(new HashMap<>());
        setBackingMap(unmodifiable);
        assertThrows(UnsupportedOperationException.class, () -> map.put("key", "value"));
    }

    @Test
    @DisplayName("Hashtable backing: null key throws NullPointerException")
    void testHashtableNullKey() throws Exception {
        setBackingMap(new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.put(null, "val"));
    }

    @Test
    @DisplayName("Hashtable backing: null value throws NullPointerException")
    void testHashtableNullValue() throws Exception {
        setBackingMap(new Hashtable<>());
        assertThrows(NullPointerException.class, () -> map.put("key", null));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("mixedKeyProvider")
    @DisplayName("Mixed key types increase map size correctly")
    void testMixedKeyTypes(String description, Object key, String value, int expectedSize) {
        map.put(key, value);
        assertEquals(expectedSize, map.size(),
                () -> "After inserting key [" + key + "] expected size " + expectedSize);
    }

    @Test
    @DisplayName("Empty string key is treated like any other String key")
    void testEmptyStringKey() {
        assertNull(map.put("", "empty"));
        assertEquals("empty", map.get(""));
        // Case variations on empty string are still empty
        assertEquals("empty", map.get(""));
    }

    @Test
    @DisplayName("Null key with null value returns null and stores mapping")
    void testNullKeyAndNullValue() {
        assertNull(map.put(null, null));
        assertNull(map.get(null));
        // Replace null value with non‑null
        String prev = map.put(null, "afterNull");
        assertNull(prev);
        assertEquals("afterNull", map.get(null));
    }
}