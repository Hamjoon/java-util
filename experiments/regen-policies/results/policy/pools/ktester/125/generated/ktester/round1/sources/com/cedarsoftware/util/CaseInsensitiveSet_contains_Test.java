package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListMap;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_contains_Test {

    private Set<Object> set;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh set for each test
        set = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the pattern consistent
        set.clear();
    }

    @Test
    void containsStringCaseInsensitive() {
        set.add("HelloWorld");
        // Same value, different case variations
        assertTrue(set.contains("HelloWorld"));
        assertTrue(set.contains("helloworld"));
        assertTrue(set.contains("HELLOWORLD"));
        assertTrue(set.contains("HeLlOwOrLd"));
    }

    @Test
    void containsMixedTypes() {
        set.add("Apple");
        set.add(42);
        set.add(true);
        // String case‑insensitivity
        assertTrue(set.contains("apple"));
        assertTrue(set.contains("APPLE"));
        // Non‑String values are compared normally
        assertTrue(set.contains(42));
        assertTrue(set.contains(true));
        // Values that were never added should be absent
        assertFalse(set.contains("Banana"));
        assertFalse(set.contains(43));
        assertFalse(set.contains(false));
    }

    @Test
    void containsNullBehaviour() {
        // By default the set does not contain null
        assertFalse(set.contains(null));
        // Adding null should make it present (the underlying map permits null keys)
        set.add(null);
        assertTrue(set.contains(null));
        // Removing null restores the original state
        set.remove(null);
        assertFalse(set.contains(null));
    }

    @Test
    void containsAfterRemoval() {
        set.add("One");
        set.add("Two");
        set.add(100);
        // Verify present before removal
        assertTrue(set.contains("one"));
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains(100));
        // Remove using a different case for the strings
        set.remove("ONE");
        set.remove("two");
        // Ensure they are no longer reported as contained
        assertFalse(set.contains("one"));
        assertFalse(set.contains("ONE"));
        assertFalse(set.contains("two"));
        assertFalse(set.contains("TWO"));
        // Non‑String element removal should behave normally
        set.remove(100);
        assertFalse(set.contains(100));
    }

    /**
     * Replaces the private final {@code map} field of a {@link CaseInsensitiveSet}
     * with the supplied map instance using reflection.  This is required for
     * tests that need a {@link ConcurrentSkipListMap} backing (null‑key
     * restrictions and natural ordering that can trigger {@code ClassCastException}).
     */
    @SuppressWarnings("unchecked")
    private CaseInsensitiveSet<Object> setWithBackingMap(Map<Object, Object> backing) throws Exception {
        CaseInsensitiveSet<Object> customSet = new CaseInsensitiveSet<>();
        Field mapField = CaseInsensitiveSet.class.getDeclaredField("map");
        mapField.setAccessible(true);
        mapField.set(customSet, backing);
        return customSet;
    }

    /**
     * Group: basic functionality.
     *
     * Covers empty‑set queries, exact‑case matches, case‑insensitive matches,
     * absent elements, null handling (expecting NPE when backed by a
     * {@link ConcurrentSkipListMap}), and type‑mismatch queries.
     */
    @Test
    void contains_basicFunctionality() throws Exception {
        // 1. Empty set – any non‑null element should be absent
        assertFalse(set.contains("any"), "Empty set must not contain any element");
        // 2. Exact case match
        set.add("Hello");
        assertTrue(set.contains("Hello"), "Exact case match should be found");
        // 3. Different case – case‑insensitive behaviour
        assertTrue(set.contains("hello"), "Different case should still be found");
        // 4. Element not present
        assertFalse(set.contains("World"), "Non‑existent element must return false");
        // 5. Null handling – use a ConcurrentSkipListMap which forbids null keys
        CaseInsensitiveSet<Object> nullSensitiveSet = setWithBackingMap(new ConcurrentSkipListMap<>());
        assertThrows(NullPointerException.class, () -> nullSensitiveSet.contains(null), "ConcurrentSkipListMap does not permit null keys, so contains(null) must throw NPE");
        // 6. Query with a different type (Integer) when only Strings are stored
        assertFalse(set.contains(123), "Querying with an Integer on a String‑only set must return false");
    }

    /**
     * Group: after removal.
     *
     * Verifies that removal with a different case eliminates the element for
     * all case variations and that duplicate additions behave correctly.
     */
    @Test
    void contains_afterRemoval() {
        // Add then remove using a different case
        set.add("Test");
        set.remove("tESt");
        assertFalse(set.contains("TeSt"), "After removal, any case variation must be absent");
        // Add "Example" twice (different case) – set should contain it once
        set.add("Example");
        // duplicate, should be ignored
        set.add("example");
        assertTrue(set.contains("example"), "Duplicate addition with different case must still be present");
    }

    /**
     * Group: duplicate addition.
     *
     * Ensures that adding the same logical element (ignoring case) twice does
     * not affect the result of {@code contains}.
     */
    @Test
    void contains_duplicateAddition() {
        set.add("Duplicate");
        // duplicate, should be ignored
        set.add("duplicate");
        assertTrue(set.contains("Duplicate"));
        assertTrue(set.contains("duplicate"));
    }

    /**
     * Group: empty string handling.
     *
     * Checks behaviour for the empty string before and after it is added.
     */
    @Test
    void contains_emptyStringHandling() {
        // Before adding – should be absent
        assertFalse(set.contains(""), "Empty set must not contain empty string");
        // After adding empty string
        set.add("");
        assertTrue(set.contains(""), "Set must contain empty string after it is added");
    }

    /**
     * Group: Unicode case folding.
     *
     * Validates that locale‑independent case folding (German ß → ss, Turkish
     * dotted I) works as expected.
     */
    @Test
    void contains_unicodeCaseFolding() {
        // German sharp‑s
        set.add("ß");
        // The library does not map ß ↔ SS, so this must be false
        assertFalse(set.contains("SS"), "German ß is not considered equal to \"SS\" by the current case‑insensitive logic");
        // Turkish dotted capital I (U+0130) vs lower‑case i + combining dot
        // "İstanbul"
        set.add("\u0130stanbul");
        // Lower‑case version using dotless i + combining dot (U+0069 U+0307)
        String lowerTurkish = "i\u0307stanbul";
        assertTrue(set.contains(lowerTurkish), "Turkish dotted I should match its lower‑case representation with combining dot");
    }

    /**
     * Group: non‑String key types.
     *
     * Confirms that non‑String elements are compared using normal equality and
     * that type mismatches do not cause false positives.
     */
    @Test
    void contains_nonStringKeyTypes() {
        // Store only Integer objects
        set.add(42);
        assertFalse(set.contains("42"), "String \"42\" must not match Integer 42");
        assertTrue(set.contains(42), "Integer 42 must be found");
    }

    /**
     * Group: ClassCastException scenarios.
     *
     * When the backing map uses natural ordering (e.g., {@link ConcurrentSkipListMap}),
     * a {@code contains} call with an incompatible key type forces the map to
     * compare incompatible objects, resulting in {@code ClassCastException}.
     */
    @Test
    void contains_classCastExceptionScenarios() throws Exception {
        // Backing map that relies on natural ordering
        CaseInsensitiveSet<Object> naturalOrderSet = setWithBackingMap(new ConcurrentSkipListMap<>());
        // Populate with a String key
        naturalOrderSet.add("Alpha");
        // 1. Query with a plain Object – should throw ClassCastException
        assertThrows(ClassCastException.class, () -> naturalOrderSet.contains(new Object()), "Querying with an Object on a String‑only set backed by natural ordering must throw CCE");
        // 2. Query with an Integer – also should throw ClassCastException
        assertThrows(ClassCastException.class, () -> naturalOrderSet.contains(42), "Querying with an Integer on a String‑only set backed by natural ordering must throw CCE");
    }
}
