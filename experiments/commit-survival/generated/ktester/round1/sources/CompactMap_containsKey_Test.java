package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class CompactMap_containsKey_Test {

    private CompactMap<String, Integer> map;

    /**
     * Simple subclass that enables case‑insensitive handling.
     * The default {@code getNewMap()} (HashMap) already supports {@code null} keys,
     * and the overridden {@code isCaseInsensitive()} makes {@code compareKeys}
     * perform a case‑insensitive comparison.
     */
    static class CaseInsensitiveCompactMap<K, V> extends CompactMap<K, V> {

        @Override
        protected boolean isCaseInsensitive() {
            return true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        map = new CompactMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the map is cleared after each test to avoid cross‑test contamination.
        map.clear();
    }

    // Parameterized source for future extensions (currently not used but kept for completeness)
    static Stream<Arguments> caseSensitiveKeyProvider() {
        return Stream.of(Arguments.of("key10", true), Arguments.of("KEY10", false));
    }

    /**
     * Empty map must report that no key is present.
     */
    @Test
    void containsKey_EmptyMap_ReturnsFalse() {
        assertFalse(map.containsKey("anyKey"));
        assertFalse(map.containsKey(null));
    }

    /**
     * Single entry map – the key that was put must be found, any other key must not.
     */
    @Test
    void containsKey_SingleEntry_ReturnsTrueForExistingKey() {
        map.put("one", 1);
        assertTrue(map.containsKey("one"));
        assertFalse(map.containsKey("two"));
        assertFalse(map.containsKey(null));
    }

    /**
     * Two entries still use the internal array storage (compactSize default is 80).
     */
    @Test
    void containsKey_TwoEntries_ArrayStorage() {
        map.put("first", 10);
        map.put("second", 20);
        assertTrue(map.containsKey("first"));
        assertTrue(map.containsKey("second"));
        assertFalse(map.containsKey("third"));
    }

    /**
     * Adding more entries than {@code compactSize()} forces the map to delegate to a regular {@link Map}.
     */
    @Test
    void containsKey_MoreThanCompactSize_DelegatedMapStorage() {
        // CompactMap's default compactSize() is 80, so we insert 81 entries.
        for (int i = 0; i < 81; i++) {
            map.put("key" + i, i);
        }
        assertEquals(81, map.size());
        // Verify a few keys at random positions.
        assertTrue(map.containsKey("key0"));
        assertTrue(map.containsKey("key40"));
        assertTrue(map.containsKey("key80"));
        assertFalse(map.containsKey("nonexistent"));
    }

    /**
     * Null keys are supported (provided the underlying map supports them).
     */
    @Test
    void containsKey_NullKey_Supported() {
        map.put(null, 999);
        map.put("present", 1);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("present"));
        assertFalse(map.containsKey("absent"));
    }

    /**
     * After clearing the map, containsKey must return false for any key.
     */
    @Test
    void containsKey_AfterClear_ReturnsFalse() {
        map.put("a", 1);
        map.put("b", 2);
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsKey("b"));
        map.clear();
        assertFalse(map.containsKey("a"));
        assertFalse(map.containsKey("b"));
        assertFalse(map.containsKey(null));
    }

    /**
     * Verify that containsKey works correctly when the map is constructed from another map.
     */
    @Test
    void containsKey_ConstructionFromOtherMap() {
        Map<String, Integer> source = new HashMap<>();
        source.put("x", 100);
        source.put("y", 200);
        CompactMap<String, Integer> fromOther = new CompactMap<>(source);
        assertTrue(fromOther.containsKey("x"));
        assertTrue(fromOther.containsKey("y"));
        assertFalse(fromOther.containsKey("z"));
    }

    /**
     * Single entry map where the key itself is {@code null}.
     */
    @Test
    void containsKey_SingleEntry_NullKey_ReturnsTrue() {
        map.put(null, 999);
        assertTrue(map.containsKey(null));
        assertFalse(map.containsKey("any"));
    }

    /**
     * Null key together with another entry – still array storage.
     */
    @Test
    void containsKey_TwoEntries_ArrayStorage_WithNullKey() {
        map.put(null, 0);
        map.put("present", 1);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("present"));
        assertFalse(map.containsKey("absent"));
    }

    /**
     * Null key among many entries – should still be found when using delegated map storage.
     */
    @Test
    void containsKey_ManyEntries_WithNullKey() {
        for (int i = 0; i < 85; i++) {
            map.put("k" + i, i);
        }
        map.put(null, 999);
        assertTrue(map.containsKey(null));
        assertTrue(map.containsKey("k0"));
        assertTrue(map.containsKey("k84"));
        assertFalse(map.containsKey("missing"));
    }

    /**
     * Verify case‑sensitivity – different case must not match.
     */
    @Test
    void containsKey_CaseSensitive_DifferentCase_ReturnsFalse() {
        map.put("key10", 10);
        assertFalse(map.containsKey("KEY10"));
    }

    /**
     * Case‑insensitive mode – subclass that overrides {@code isCaseInsensitive()} to {@code true}.
     */
    @Test
    void containsKey_CaseInsensitiveMode_MixedCaseKey() {
        CompactMap<String, Integer> ciMap = new CaseInsensitiveCompactMap<>();
        ciMap.put("mixed", 42);
        assertTrue(ciMap.containsKey("MiXeD"));
        assertFalse(ciMap.containsKey("unrelated"));
    }

    @ParameterizedTest(name = "containsKey({0}) should be {1}")
    @MethodSource("caseSensitiveKeyProvider")
    void containsKey_Parameterized_CaseSensitive(String key, boolean expected) {
        map.put("key10", 10);
        assertEquals(expected, map.containsKey(key));
    }
}