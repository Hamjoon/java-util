package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link CompactCIHashSet}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction (empty, from collection, null collection)</li>
 *   <li>Case‑insensitive behavior for {@code add}, {@code contains}, {@code remove},
 *       {@code addAll} and {@code retainAll}</li>
 *   <li>Return values of the protected helpers {@code isCaseInsensitive()} and
 *       {@code getNewSet()}</li>
 *   <li>Standard {@link Set} contract aspects (size, emptiness, iterator)</li>
 * </ul>
 *
 * No mocking or subclassing of library types is performed – only the public
 * constructors and methods listed in the supplied API are used.  Reflection is
 * employed solely to access the protected helper methods for verification.
 */
public class CompactCIHashSetTest {

    /*** 1. Constructor tests ***/

    @Test
    public void defaultConstructorCreatesEmptySet() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("Newly constructed set should be empty", set.isEmpty());
        assertEquals("Size of new set must be 0", 0, set.size());
    }

    @Test
    public void constructorFromCollectionCopiesElements() {
        Collection<String> source = Arrays.asList("One", "Two", "Three");
        CompactCIHashSet<String> set = new CompactCIHashSet<>(source);
        assertEquals("Set size must match source collection size", source.size(), set.size());
        for (String s : source) {
            assertTrue("Set must contain element '" + s + "'", set.contains(s));
        }
    }

    @Test(expected = NullPointerException.class)
    public void constructorFromNullCollectionThrowsNPE() {
        new CompactCIHashSet<String>(null);
    }

    /*** 2. Case‑insensitive core behavior ***/

    @Test
    public void addIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        assertTrue("First add should succeed", set.add("Hello"));
        assertFalse("Adding same word with different case must be rejected", set.add("hello"));
        assertTrue("Set must contain lower‑cased view", set.contains("HELLO"));
    }

    @Test
    public void containsIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("World");
        assertTrue("Contains should be case‑insensitive (lower)", set.contains("world"));
        assertTrue("Contains should be case‑insensitive (upper)", set.contains("WORLD"));
        assertTrue("Contains should be case‑insensitive (mixed)", set.contains("WoRlD"));
    }

    @Test
    public void removeIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.add("RemoveMe");
        assertTrue("Removal with exact case must succeed", set.remove("RemoveMe"));
        assertTrue("Set should be empty after removal", set.isEmpty());

        // Re‑add and remove using different case
        set.add("RemoveMe");
        assertTrue("Removal with different case must also succeed", set.remove("removeme"));
        assertTrue("Set should be empty after case‑insensitive removal", set.isEmpty());
    }

    @Test
    public void addAllPreservesCaseInsensitivity() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        Collection<String> toAdd = Arrays.asList("Alpha", "BETA", "gamma");
        assertTrue("addAll should report changes", set.addAll(toAdd));
        assertEquals("Size must match number of distinct strings", 3, set.size());

        // Adding duplicates with different case should not change the set
        Collection<String> dupes = Arrays.asList("alpha", "beta", "GAMMA", "Delta");
        assertTrue("addAll should report true because of new element 'Delta'", set.addAll(dupes));
        assertEquals("Size must now be 4 (Delta added, others ignored)", 4, set.size());
        assertTrue("Set must contain 'delta' in any case", set.contains("DELTA"));
    }

    @Test
    public void retainAllIsCaseInsensitive() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three", "Four"));

        // Keep only "two" and "FOUR" (different cases)
        Collection<String> keep = Arrays.asList("two", "FOUR");
        assertTrue("retainAll should modify the set", set.retainAll(keep));
        assertEquals("Only two elements must remain", 2, set.size());
        assertTrue(set.contains("TWO"));
        assertTrue(set.contains("four"));
    }

    /*** 3. Protected helper methods ***/

    @Test
    public void isCaseInsensitiveReturnsTrue() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        Method m = CompactSet.class.getDeclaredMethod("isCaseInsensitive");
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(set);
        assertTrue("isCaseInsensitive() must return true for CI set", result);
    }

    @Test
    public void getNewSetReturnsNull() throws Exception {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        Method m = CompactSet.class.getDeclaredMethod("getNewSet");
        m.setAccessible(true);
        Object result = m.invoke(set);
        assertNull("getNewSet() is overridden to return null", result);
    }

    /*** 4. Iterator and toArray sanity checks ***/

    @Test
    public void iteratorIteratesInCaseInsensitiveManner() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("a", "B", "c"));
        Iterator<String> it = set.iterator();
        // Collect elements via iterator
        java.util.Set<String> collected = new java.util.HashSet<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat(collected, containsInAnyOrder("a", "B", "c"));
    }

    @Test
    public void toArrayReturnsAllElements() {
        CompactCIHashSet<String> set = new CompactCIHashSet<>();
        set.addAll(Arrays.asList("x", "Y", "z"));
        Object[] arr = set.toArray();
        assertEquals("Array length must match set size", set.size(), arr.length);
        assertThat(Arrays.asList(arr), containsInAnyOrder("x", "Y", "z"));
    }

    /*** 5. Equality and hashCode contract (basic) ***/

    @Test
    public void equalsAndHashCodeRespectCaseInsensitivity() {
        CompactCIHashSet<String> set1 = new CompactCIHashSet<>();
        CompactCIHashSet<String> set2 = new CompactCIHashSet<>();
        set1.addAll(Arrays.asList("One", "Two"));
        set2.addAll(Arrays.asList("one", "TWO"));
        assertEquals("Sets with same elements ignoring case must be equal", set1, set2);
        assertEquals("Equal sets must have same hashCode", set1.hashCode(), set2.hashCode());
    }
}
