package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashSet}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Both constructors (default and collection‑based)</li>
 *   <li>Case‑insensitive behavior of {@code add}, {@code contains}, {@code remove}</li>
 *   <li>Standard {@link Set} contract methods inherited from {@link CompactSet}</li>
 *   <li>Edge cases such as {@code null} elements, duplicate case‑variants, and empty collections</li>
 *   <li>Deprecated API {@code getNewSet()} returning {@code null}</li>
 *   <li>Verification that {@code isCaseInsensitive()} is {@code true}</li>
 * </ul>
 * </p>
 *
 * <p>
 * No mocking frameworks are used; all objects are created via the public API
 * supplied in the class source and its declared dependencies.
 * </p>
 */
public class CompactCIHashSetTest {

    private CompactCIHashSet<String> emptySet;
    private CompactCIHashSet<String> prePopulatedSet;

    @Before
    public void setUp() {
        emptySet = new CompactCIHashSet<>();
        prePopulatedSet = new CompactCIHashSet<>(Arrays.asList("Apple", "Banana", "Cherry"));
    }

    /*** Constructor Tests ***/

    @Test
    public void defaultConstructorCreatesEmptyCaseInsensitiveSet() {
        assertTrue("Newly created set should be empty", emptySet.isEmpty());
        assertEquals("Size of empty set must be 0", 0, emptySet.size());
        assertTrue("isCaseInsensitive() must report true", emptySet.isCaseInsensitive());
    }

    @Test
    public void collectionConstructorCopiesElementsCaseInsensitively() {
        // The constructor should add all elements from the supplied collection
        assertEquals("Pre‑populated set should contain 3 distinct elements", 3, prePopulatedSet.size());

        // Verify case‑insensitive contains
        assertTrue(prePopulatedSet.contains("apple"));
        assertTrue(prePopulatedSet.contains("BANANA"));
        assertTrue(prePopulatedSet.contains("cHeRrY"));
    }

    @Test(expected = NullPointerException.class)
    public void collectionConstructorThrowsNPEWhenNullPassed() {
        new CompactCIHashSet<String>((Collection<String>) null);
    }

    /*** Case‑Insensitive Behavior ***/

    @Test
    public void addIsCaseInsensitiveAndDoesNotCreateDuplicates() {
        assertTrue(emptySet.add("Apple"));
        // Adding the same word with different case must not increase the set size
        assertFalse("Adding a case‑variant should return false (duplicate)", emptySet.add("apple"));
        assertEquals("Set size must remain 1 after duplicate case‑variant add", 1, emptySet.size());

        // Verify contains works for any case
        assertTrue(emptySet.contains("APPLE"));
        assertTrue(emptySet.contains("ApPlE"));
    }

    @Test
    public void removeIsCaseInsensitive() {
        emptySet.add("Banana");
        assertTrue("Remove should succeed regardless of case", emptySet.remove("BANANA"));
        assertFalse("Set should be empty after removal", emptySet.contains("banana"));
        assertEquals("Size must be 0 after removal", 0, emptySet.size());
    }

    @Test
    public void containsHandlesNullGracefully() {
        // According to Set contract, contains(null) should return false unless null was added
        assertFalse("Empty set must not contain null", emptySet.contains(null));

        emptySet.add(null);
        assertTrue("Set should contain null after it is added", emptySet.contains(null));
        assertEquals("Size must be 1 after adding null", 1, emptySet.size());

        // Removing null should work
        assertTrue(emptySet.remove(null));
        assertFalse(emptySet.contains(null));
        assertEquals("Size must be 0 after removing null", 0, emptySet.size());
    }

    /*** Bulk Operations ***/

    @Test
    public void addAllRespectsCaseInsensitivity() {
        Collection<String> toAdd = Arrays.asList("Dog", "cat", "DOG", "Cat");
        assertTrue(emptySet.addAll(toAdd));
        // Only two distinct case‑insensitive values should be present
        assertEquals("addAll should result in 2 distinct elements", 2, emptySet.size());
        assertTrue(emptySet.contains("dog"));
        assertTrue(emptySet.contains("CAT"));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElementsCaseInsensitively() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>(Arrays.asList("One", "Two", "Three"));
        assertTrue(set.retainAll(Arrays.asList("ONE", "four")));
        // Only "One" (case‑insensitive) should remain
        assertEquals(1, set.size());
        assertTrue(set.contains("one"));
        assertFalse(set.contains("two"));
    }

    @Test
    public void removeAllEliminatesElementsRegardlessOfCase() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>(Arrays.asList("Alpha", "Beta", "Gamma"));
        assertTrue(set.removeAll(Arrays.asList("ALPHA", "beta")));
        assertEquals(1, set.size());
        assertTrue(set.contains("Gamma"));
        assertFalse(set.contains("Alpha"));
        assertFalse(set.contains("Beta"));
    }

    /*** Iterator Behavior ***/

    @Test
    public void iteratorTraversesAllElementsCaseInsensitively() {
        Iterator<String> it = prePopulatedSet.iterator();
        // Collect elements via iterator
        java.util.Set<String> iterated = new java.util.HashSet<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals("Iterator must return exactly the elements present", 3, iterated.size());
        assertThat(iterated, containsInAnyOrder("Apple", "Banana", "Cherry"));
    }

    @Test(expected = NoSuchElementException.class)
    public void iteratorThrowsNoSuchElementExceptionWhenExhausted() {
        Iterator<String> it = emptySet.iterator();
        it.next(); // should throw NoSuchElementException
    }

    /*** Clear and toArray ***/

    @Test
    public void clearEmptiesTheSet() {
        prePopulatedSet.clear();
        assertTrue(prePopulatedSet.isEmpty());
        assertEquals(0, prePopulatedSet.size());
    }

    @Test
    public void toArrayReturnsAllElementsInNoParticularOrder() {
        Object[] array = prePopulatedSet.toArray();
        assertEquals(3, array.length);
        // Verify that each expected element is present
        assertThat(Arrays.asList(array), containsInAnyOrder("Apple", "Banana", "Cherry"));
    }

    /*** Deprecated API ***/

    @Test
    public void getNewSetIsDeprecatedAndReturnsNull() {
        // The method is protected; we access via a subclass that exposes it for testing
        class Exposer extends CompactCIHashSet<String> {
            Exposer() { super(); }
            @Override
            public Set<String> exposeGetNewSet() {
                return super.getNewSet();
            }
        }
        Exposer e = new Exposer();
        assertNull("Deprecated getNewSet() must return null", e.exposeGetNewSet());
    }

    /*** Equality and HashCode ***/

    @Test
    public void equalsAndHashCodeRespectCaseInsensitivity() {
        CompactCIHashSet<String> setA = new CompactCIHashSet<>();
        CompactCIHashSet<String> setB = new CompactCIHashSet<>();

        setA.add("Key");
        setB.add("kEy");

        assertTrue("Sets with case‑insensitive equal elements must be equal", setA.equals(setB));
        assertEquals("Hash codes must be equal for equal sets", setA.hashCode(), setB.hashCode());
    }

    /*** toString Representation ***/

    @Test
    public void toStringContainsAllElements() {
        String repr = prePopulatedSet.toString();
        // The exact format is not guaranteed, but it must contain each element's string representation
        assertThat(repr, allOf(containsString("Apple"), containsString("Banana"), containsString("Cherry")));
    }
}
