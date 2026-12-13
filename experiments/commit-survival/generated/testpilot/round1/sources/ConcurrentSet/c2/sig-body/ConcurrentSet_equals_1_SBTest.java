package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;

/**
 * Tests for {@link ConcurrentSet#equals(Object)}.
 */
public class ConcurrentSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // ----- basic equality with another Set having same elements in different order -----
        ConcurrentSet<Integer> cs = new ConcurrentSet<>();
        cs.addAll(Arrays.asList(1, 2, 3));

        Set<Integer> hash = new HashSet<>(Arrays.asList(3, 2, 1));
        assertTrue("ConcurrentSet should be equal to another Set with same elements", cs.equals(hash));
        // symmetry: HashSet's equals should also consider ConcurrentSet equal
        assertTrue("HashSet should be equal to ConcurrentSet with same elements", hash.equals(cs));

        // ----- inequality when sizes differ -----
        Set<Integer> smaller = new HashSet<>(Arrays.asList(1, 2));
        assertFalse("ConcurrentSet should not be equal to a Set with different size", cs.equals(smaller));

        // ----- inequality when an element differs -----
        Set<Integer> different = new HashSet<>(Arrays.asList(1, 2, 4));
        assertFalse("ConcurrentSet should not be equal to a Set with a different element", cs.equals(different));

        // ----- handling of null elements -----
        ConcurrentSet<Integer> csWithNull = new ConcurrentSet<>();
        csWithNull.add(null);
        csWithNull.add(5);

        Set<Integer> otherWithNull = new HashSet<>(Arrays.asList(null, 5));
        assertTrue("Sets containing the same null element should be equal", csWithNull.equals(otherWithNull));

        Set<Integer> otherWithoutNull = new HashSet<>(Arrays.asList(5));
        assertFalse("Sets differing by presence of null should not be equal", csWithNull.equals(otherWithoutNull));

        // ----- non‑Set argument -----
        assertFalse("ConcurrentSet should return false when compared with a non‑Set object", cs.equals("not a set"));

        // ----- Set that throws ClassCastException on contains -----
        @SuppressWarnings("unchecked")
        Set<Integer> throwingSet = Mockito.mock(Set.class);
        // make contains throw ClassCastException for any argument
        Mockito.when(throwingSet.contains(Mockito.any())).thenThrow(ClassCastException.class);
        // equals should catch the exception and return false
        assertFalse("ConcurrentSet should return false if other Set throws ClassCastException", cs.equals(throwingSet));

        // ----- Set that throws NullPointerException on contains (e.g., a custom Set) -----
        @SuppressWarnings("unchecked")
        Set<Integer> npeSet = Mockito.mock(Set.class);
        Mockito.when(npeSet.contains(Mockito.any())).thenThrow(NullPointerException.class);
        assertFalse("ConcurrentSet should return false if other Set throws NullPointerException", cs.equals(npeSet));
    }
}
