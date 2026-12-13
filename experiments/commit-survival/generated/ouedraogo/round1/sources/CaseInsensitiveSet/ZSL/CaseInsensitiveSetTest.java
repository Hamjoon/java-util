package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Comprehensive JUnit‑4 test suite for {@link CaseInsensitiveSet}.
 * The tests cover:
 * <ul>
 *   <li>all public constructors</li>
 *   <li>basic Set contract (add, remove, contains, size, isEmpty, clear)</li>
 *   <li>case‑insensitive behaviour for {@code String} elements</li>
 *   <li>preservation of original case when iterating or converting to arrays</li>
 *   <li>bulk operations (addAll, removeAll, retainAll, containsAll)</li>
 *   <li>equals() and hashCode() consistency</li>
 *   <li>deprecated convenience methods {@code plus} and {@code minus}</li>
 *   <li>handling of {@code null} elements</li>
 * </ul>
 */
public class CaseInsensitiveSetTest {

    /* ---------------------------------------------------------------------- */
    /*  Constructor tests                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void defaultConstructorCreatesEmptySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    @Test
    public void constructorWithCollectionCopiesElements() {
        List<String> source = Arrays.asList("One", "Two", "Three");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(source));
    }

    @Test
    public void constructorWithSortedSetUsesTreeMapBacking() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("alpha", "beta"));
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(sorted);
        assertEquals(2, set.size());
        assertTrue(set.contains("ALPHA"));
        assertTrue(set.contains("Beta"));
    }

    @Test
    public void constructorWithInitialCapacityCreatesEmptySet() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(42);
        assertTrue(set.isEmpty());
    }

    @Test
    public void constructorWithInitialCapacityAndLoadFactorCreatesEmptySet() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>(10, 0.75f);
        assertTrue(set.isEmpty());
    }

    @Test
    public void constructorWithSourceAndBackingMapCopiesElements() {
        List<String> source = Arrays.asList("x", "y");
        // Use the default backing map (a fresh CaseInsensitiveMap) by delegating to the other ctor.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>(source, new java.util.HashMap<>());
        assertEquals(2, set.size());
        assertTrue(set.containsAll(source));
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic add / contains / remove behaviour                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void addStringIsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertFalse(set.add("hello")); // duplicate, different case
        assertEquals(1, set.size());
        assertTrue(set.contains("HELLO"));
        assertTrue(set.contains("Hello"));
    }

    @Test
    public void addNonStringElementsAreHandledNormally() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        Integer i = 123;
        String s = "123";
        assertTrue(set.add(i));
        assertTrue(set.add(s));
        assertEquals(2, set.size());
        // The integer and the string are distinct keys
        assertTrue(set.contains(i));
        assertTrue(set.contains(s));
    }

    @Test
    public void removeStringIsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("World");
        assertTrue(set.remove("world"));
        assertFalse(set.contains("WORLD"));
        assertEquals(0, set.size());
    }

    @Test
    public void removeNonStringElement() {
        CaseInsensitiveSet<Integer> set = new CaseInsensitiveSet<>();
        set.add(5);
        assertTrue(set.remove(5));
        assertFalse(set.contains(5));
        assertEquals(0, set.size());
    }

    @Test
    public void addNullAndRemoveNull() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add(null));
        assertTrue(set.contains(null));
        assertEquals(1, set.size());
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        assertEquals(0, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Bulk operations                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void addAllCopiesAllElementsAndRespectsCaseInsensitivity() {
        List<String> source = Arrays.asList("A", "b", "C", "a");
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.addAll(source));
        assertEquals(3, set.size()); // "A" and "a" collapse
        assertTrue(set.containsAll(Arrays.asList("a", "B", "c")));
    }

    @Test
    public void containsAllIsCaseInsensitive() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Alpha", "Beta"));
        assertTrue(set.containsAll(Arrays.asList("alpha", "BETA")));
        assertFalse(set.containsAll(Arrays.asList("alpha", "Gamma")));
    }

    @Test
    public void retainAllKeepsOnlySpecifiedElementsCaseInsensitively() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two", "three"));
        Collection<String> retain = Arrays.asList("ONE", "THREE", "four");
        assertTrue(set.retainAll(retain));
        assertEquals(2, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("three"));
        assertFalse(set.contains("two"));
    }

    @Test
    public void removeAllEliminatesSpecifiedElementsCaseInsensitively() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("red", "green", "blue"));
        Collection<String> toRemove = Arrays.asList("GREEN", "yellow");
        assertTrue(set.removeAll(toRemove));
        assertEquals(2, set.size());
        assertFalse(set.contains("green"));
        assertTrue(set.contains("red"));
        assertTrue(set.contains("blue"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Iterator and array conversion                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void iteratorReturnsOriginalCaseStrings() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("AbC", "DeF"));
        Iterator<String> it = set.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        // The order is undefined (backed by a map), but the case must be preserved.
        assertThat(iterated, containsInAnyOrder("AbC", "DeF"));
    }

    @Test
    public void toArrayReturnsElementsPreservingCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("XyZ", "abc"));
        Object[] array = set.toArray();
        assertEquals(2, array.length);
        assertThat(Arrays.asList(array), containsInAnyOrder("XyZ", "abc"));
    }

    @Test
    public void toArrayTypedReturnsElementsPreservingCase() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("Foo", "Bar"));
        String[] typed = set.toArray(new String[0]);
        assertEquals(2, typed.length);
        assertThat(Arrays.asList(typed), containsInAnyOrder("Foo", "Bar"));
    }

    /* ---------------------------------------------------------------------- */
    /*  equals() and hashCode()                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void equalsConsidersCaseInsensitiveContent() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("a", "B", "c"));
        set2.addAll(Arrays.asList("A", "b", "C"));
        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void equalsHandlesNonStringElementsAndNulls() {
        CaseInsensitiveSet<Object> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<Object> set2 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList(1, "X", null));
        set2.addAll(Arrays.asList(1, "x", null));
        assertTrue(set1.equals(set2));
        assertEquals(set1.hashCode(), set2.hashCode());
    }

    @Test
    public void equalsReturnsFalseForDifferentSizesOrContents() {
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set1.addAll(Arrays.asList("a", "b"));
        set2.addAll(Arrays.asList("a", "c"));
        assertFalse(set1.equals(set2));
    }

    /* ---------------------------------------------------------------------- */
    /*  clear / isEmpty                                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void clearEmptiesTheSet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("one", "two"));
        assertFalse(set.isEmpty());
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  Deprecated convenience methods                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void plusAddsElementsAndMinusRemovesElements() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        // plus(Iterable)
        set.plus(Arrays.asList("Alpha", "Beta"));
        assertEquals(2, set.size());
        // plus(Object)
        set.plus("Gamma");
        assertEquals(3, set.size());
        // minus(Iterable)
        set.minus(Arrays.asList("beta", "delta"));
        assertEquals(2, set.size());
        assertTrue(set.contains("Alpha"));
        assertTrue(set.contains("Gamma"));
        // minus(Object)
        set.minus("ALPHA");
        assertEquals(1, set.size());
        assertTrue(set.contains("Gamma"));
    }

    /* ---------------------------------------------------------------------- */
    /*  toString() sanity check                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void toStringReflectsUnderlyingKeySet() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("x", "y"));
        String str = set.toString();
        assertThat(str, startsWith("["));
        assertThat(str, containsString("x"));
        assertThat(str, containsString("y"));
    }
}
