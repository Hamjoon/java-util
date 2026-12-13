package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link CompactCIHashSet}.
 *
 * The tests focus on the public behaviour inherited from {@link CompactSet}
 * while also verifying the case‑insensitive contract introduced by
 * {@link CompactCIHashSet#isCaseInsensitive()}.
 *
 * All tests use real objects – no mocking – and rely only on the public API
 * described in the problem statement.
 */
public class CompactCIHashSetTest {

    private CompactCIHashSet<String> set;

    @Before
    public void setUp() {
        set = new CompactCIHashSet<>();
    }

    /*** Constructor Tests ***/

    @Test
    public void defaultConstructorCreatesEmptySet() {
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of new set should be 0", 0, set.size());
    }

    @Test
    public void constructorFromCollectionCopiesElementsCaseInsensitively() {
        List<String> src = Arrays.asList("One", "TWO", "three", "ONE");
        CompactCIHashSet<String> fromCollection = new CompactCIHashSet<>(src);
        // "ONE" duplicates "One" -> only 3 distinct elements
        assertEquals(3, fromCollection.size());
        assertTrue(fromCollection.contains("one"));
        assertTrue(fromCollection.contains("two"));
        assertTrue(fromCollection.contains("THREE"));
    }

    @Test(expected = NullPointerException.class)
    public void constructorFromNullCollectionThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    /*** Add / Contains / Remove Tests ***/

    @Test
    public void addIsCaseInsensitive() {
        assertTrue(set.add("Apple"));
        // duplicate in different case must not be added
        assertFalse("Adding a case‑variant should return false", set.add("APPLE"));
        assertEquals(1, set.size());
        assertTrue("Set should contain value regardless of case", set.contains("apple"));
    }

    @Test
    public void removeIsCaseInsensitive() {
        set.add("Banana");
        assertTrue(set.remove("BANANA"));
        assertFalse(set.contains("banana"));
        assertEquals(0, set.size());
    }

    /*** Bulk Operations ***/

    @Test
    public void addAllHandlesCaseInsensitivity() {
        List<String> items = Arrays.asList("cat", "Dog", "CAT", "dog", "Elephant");
        assertTrue(set.addAll(items));
        // "cat"/"CAT" and "Dog"/"dog" are duplicates
        assertEquals(3, set.size());
        assertThat(set, containsInAnyOrder("cat", "Dog", "Elephant"));
    }

    @Test
    public void containsAllIsCaseInsensitive() {
        set.addAll(Arrays.asList("alpha", "Beta"));
        assertTrue(set.containsAll(Arrays.asList("ALPHA", "beta")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void retainAllKeepsOnlyMatchingElementsCaseInsensitively() {
        set.addAll(Arrays.asList("One", "TWO", "Three"));
        boolean changed = set.retainAll(Arrays.asList("ONE", "three"));
        assertTrue("retainAll should report a change", changed);
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("three"));
        assertFalse(set.contains("two"));
    }

    @Test
    public void removeAllEliminatesMatchingElementsCaseInsensitively() {
        set.addAll(Arrays.asList("x", "Y", "z"));
        boolean changed = set.removeAll(Arrays.asList("X", "y"));
        assertTrue("removeAll should report a change", changed);
        assertEquals(1, set.size());
        assertTrue(set.contains("z"));
        assertFalse(set.contains("x"));
        assertFalse(set.contains("y"));
    }

    /*** Iterator / Array Conversion ***/

    @Test
    public void iteratorTraversesAllElements() {
        set.addAll(Arrays.asList("A", "b", "C"));
        Set<String> iterated = new HashSet<>();
        for (String s : set) {
            iterated.add(s);
        }
        assertEquals(set.size(), iterated.size());
        assertTrue(iterated.containsAll(Arrays.asList("A", "b", "C")));
    }

    @Test
    public void toArrayReturnsAllElements() {
        set.addAll(Arrays.asList("first", "SECOND"));
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        assertThat(Arrays.asList(array), containsInAnyOrder("first", "SECOND"));
    }

    @Test
    public void toTypedArrayRespectsRuntimeType() {
        set.addAll(Arrays.asList("x", "Y"));
        String[] typed = set.toArray(new String[0]);
        assertEquals(2, typed.length);
        assertThat(Arrays.asList(typed), containsInAnyOrder("x", "Y"));
    }

    /*** Equality, Hashing & String Representation ***/

    @Test
    public void equalsIsCaseInsensitiveAndOrderIndependent() {
        CompactCIHashSet<String> a = new CompactCIHashSet<>(Arrays.asList("a", "B"));
        CompactCIHashSet<String> b = new CompactCIHashSet<>(Arrays.asList("A", "b"));
        assertEquals("Sets with same elements (ignoring case) must be equal", a, b);
        assertEquals("Hash codes must be equal for equal sets", a.hashCode(), b.hashCode());
    }

    @Test
    public void toStringProvidesNonNullRepresentation() {
        set.addAll(Arrays.asList("alpha", "beta"));
        String repr = set.toString();
        assertNotNull("toString should never return null", repr);
        // Simple sanity check – representation contains at least one element name
        assertThat(repr, containsString("alpha"));
        assertThat(repr, containsString("beta"));
    }

    /*** Configuration API ***/

    @Test
    public void getConfigReturnsNonNullMap() {
        Map<String, Object> cfg = set.getConfig();
        assertNotNull("Configuration map must not be null", cfg);
        // The config map for a case‑insensitive set should contain the flag set to true
        assertTrue("Configuration should indicate case‑insensitivity",
                Boolean.TRUE.equals(cfg.get("caseInsensitive")));
    }

    @Test
    public void withConfigPreservesElements() {
        set.addAll(Arrays.asList("one", "two"));
        Map<String, Object> custom = new HashMap<>();
        custom.put("someKey", "someValue");
        CompactSet<String> newSet = set.withConfig(custom);
        // The returned set should still contain the original elements (case‑insensitively)
        assertTrue(newSet.contains("ONE"));
        assertTrue(newSet.contains("Two"));
        assertEquals(2, newSet.size());
    }

    /*** Miscellaneous ***/

    @Test
    public void clearEmptiesTheSet() {
        set.addAll(Arrays.asList("a", "b", "c"));
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void isDefaultCompactSetReturnsTrueForDefaultConstruction() {
        // The default constructor creates a CompactSet with the default compact size
        assertTrue("Default construction should be a default compact set", set.isDefaultCompactSet());
    }

    @Test
    public void isCaseInsensitiveReturnsTrue() {
        // Directly test the protected method via reflection since it's protected
        try {
            java.lang.reflect.Method m = CompactCIHashSet.class.getDeclaredMethod("isCaseInsensitive");
            m.setAccessible(true);
            Object result = m.invoke(set);
            assertTrue("isCaseInsensitive must return true", (Boolean) result);
        } catch (Exception e) {
            fail("Reflection on isCaseInsensitive failed: " + e);
        }
    }
}
