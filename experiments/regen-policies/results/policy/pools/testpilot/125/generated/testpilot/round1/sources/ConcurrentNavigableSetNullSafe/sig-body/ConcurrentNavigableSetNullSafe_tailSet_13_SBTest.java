package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_SBTest {

    @Test
    public void testTailSet() {
        // Prepare a collection containing a null and several strings.
        Collection<String> source = Arrays.asList(null, "a", "b", "c");
        // The class under test masks nulls internally, so we can use a natural order comparator.
        Comparator<String> comparator = Comparator.naturalOrder();

        // Create the null‑safe concurrent navigable set.
        ConcurrentNavigableSetNullSafe<String> original =
                new ConcurrentNavigableSetNullSafe<>(source, comparator);

        // Verify the original set contains all four elements (null is allowed).
        assertEquals(4, original.size());
        assertTrue(original.contains(null));
        assertTrue(original.containsAll(Arrays.asList("a", "b", "c")));

        // 1️⃣ tailSet from null inclusive → should contain every element.
        NavigableSet<String> tailFromNullInc = original.tailSet(null, true);
        assertEquals(4, tailFromNullInc.size());
        assertThat(tailFromNullInc, Matchers.containsInAnyOrder(null, "a", "b", "c"));

        // 2️⃣ tailSet from "b" exclusive → should contain only "c".
        NavigableSet<String> tailFromBExc = original.tailSet("b", false);
        assertEquals(1, tailFromBExc.size());
        assertThat(tailFromBExc, Matchers.contains("c"));
        assertFalse(tailFromBExc.contains("b"));
        assertFalse(tailFromBExc.contains(null));
        assertFalse(tailFromBExc.contains("a"));

        // 3️⃣ tailSet from "b" inclusive → should contain "b" and "c".
        NavigableSet<String> tailFromBInc = original.tailSet("b", true);
        assertEquals(2, tailFromBInc.size());
        assertThat(tailFromBInc, Matchers.containsInAnyOrder("b", "c"));

        // 4️⃣ Mutability test: adding through the tail set must affect the original set.
        tailFromBInc.add("d");
        assertTrue(original.contains("d"));
        assertTrue(tailFromBInc.contains("d"));
        assertEquals(5, original.size());

        // 5️⃣ Mutability test: removing through the tail set must affect the original set.
        boolean removed = tailFromBInc.remove("b");
        assertTrue(removed);
        assertFalse(original.contains("b"));
        assertFalse(tailFromBInc.contains("b"));
        assertEquals(4, original.size());
    }
}
