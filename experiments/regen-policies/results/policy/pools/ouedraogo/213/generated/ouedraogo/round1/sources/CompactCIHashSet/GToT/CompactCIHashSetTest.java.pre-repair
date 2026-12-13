package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;

/**
 * JUnit‑4 test suite for {@link CompactCIHashSet}.
 *
 * The tests are grouped in three logical sections that follow the
 * step‑by‑step instructions given in the task description:
 *
 * 1. **Public API extraction** – the only public members declared directly
 *    in {@code CompactCIHashSet} are the two constructors.  All other
 *    operations are inherited from {@link CompactSet} (which implements
 *    {@link java.util.Set}).
 *
 * 2. **Basic functionality tests** – each public constructor gets a simple
 *    test that verifies the object can be created and behaves like a normal
 *    Set with case‑insensitive semantics.
 *
 * 3. **Edge‑case & exception tests** – focus on the special behaviour of the
 *    case‑insensitive implementation and on the contract of the collection‑
 *    based constructor (null argument, empty collection, duplicate elements
 *    with different capitalisation, etc.).
 *
 * The test class does **not** use any mocking frameworks or external
 * libraries other than JUnit and Hamcrest, as required.
 */
public class CompactCIHashSetTest {

    /* --------------------------------------------------------------------- *
     *  1.  PUBLIC API OF CompactCIHashSet
     * --------------------------------------------------------------------- *
     *
     *  public CompactCIHashSet()
     *  public CompactCIHashSet(Collection<E> other)
     *
     *  All other public methods are inherited from CompactSet (size, add,
     *  contains, remove, etc.).  The tests below therefore also exercise those
     *  inherited methods to prove that the case‑insensitive behaviour works
     *  correctly.
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  2.  BASIC TEST CASES
     * --------------------------------------------------------------------- */

    /** Default constructor creates an empty, case‑insensitive set. */
    @Test
    public void testDefaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("New set should be empty", set.isEmpty());
        assertEquals("Size of a new set must be 0", 0, set.size());
    }

    /** Adding a value and checking it with a different case works. */
    @Test
    public void testAddAndContainsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("add() must return true for a new element", set.add("Hello"));
        assertTrue("contains() must be case‑insensitive", set.contains("hello"));
        assertTrue("contains() must be case‑insensitive (upper case)", set.contains("HELLO"));
        assertEquals("Size must be 1 after adding a duplicate with different case", 1, set.size());
    }

    /** Collection‑based constructor copies all elements (case‑insensitively). */
    @Test
    public void testCollectionConstructorCopiesElements() {
        Collection<String> source = new ArrayList<>();
        Collections.addAll(source, "One", "Two", "three");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);

        assertEquals("All elements must be copied", source.size(), set.size());
        assertTrue(set.contains("ONE"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("ThReE"));
    }

    /* --------------------------------------------------------------------- *
     *  3.  EDGE‑CASE & EXCEPTION TESTS
     * --------------------------------------------------------------------- */

    /** Passing {@code null} to the collection constructor must throw NPE. */
    @Test(expected = NullPointerException.class)
    public void testCollectionConstructorNullThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    /** An empty collection results in an empty set (no exception). */
    @Test
    public void testCollectionConstructorWithEmptyCollection() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>(Collections.emptyList());
        assertTrue("Set should be empty when constructed with an empty collection", set.isEmpty());
        assertEquals(0, set.size());
    }

    /** Adding the same logical element with different capitalisation does not increase size. */
    @Test
    public void testDuplicateElementsWithDifferentCaseDoNotIncreaseSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue(set.add("Apple"));
        assertFalse("Second add of same logical value should return false", set.add("apple"));
        assertFalse("Third add with different case should also return false", set.add("APpLe"));
        assertEquals("Size must be 1 after duplicate adds", 1, set.size());
    }

    /** Removing an element using a different case works as expected. */
    @Test
    public void testRemoveCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("Banana");
        assertTrue("remove() must succeed with different case", set.remove("BANANA"));
        assertTrue("Set must be empty after removal", set.isEmpty());
    }

    /** {@code containsAll} respects case‑insensitivity for each element. */
    @Test
    public void testContainsAllCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("cat", "Dog", "FISH"));
        Collection<String> query = java.util.Arrays.asList("CAT", "dog", "fish");
        assertTrue("containsAll must be case‑insensitive", set.containsAll(query));
    }

    /** Adding {@code null} is allowed (behaviour mirrors that of CompactSet). */
    @Test
    public void testAddNullElement() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("add(null) should return true for the first null", set.add(null));
        assertFalse("add(null) again should return false (duplicate)", set.add(null));
        assertTrue("contains(null) must be true after adding null", set.contains(null));
        assertEquals("Size must be 1 after adding a single null element", 1, set.size());
    }

    /** The set reports correct size after a mixture of case‑variant adds and removals. */
    @Test
    public void testMixedOperationsMaintainCorrectSize() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("Alpha");
        set.add("beta");
        set.add("GAMMA");
        assertEquals(3, set.size());

        // duplicate with different case – should not increase size
        set.add("ALPHA");
        assertEquals(3, set.size());

        // remove using different case
        set.remove("Beta");
        assertEquals(2, set.size());

        // clear the set
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /** Verify that {@code toString()} contains the elements in a case‑insensitive way. */
    @Test
    public void testToStringContainsElementsIgnoringCase() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(java.util.Arrays.asList("One", "Two"));
        String s = set.toString();
        // The exact format is not defined, but both logical values must appear.
        assertThat(s, both(containsString("One")).and(containsString("Two")));
    }
}
