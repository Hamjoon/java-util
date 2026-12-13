package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.BooleanSupplier;

public class SealableNavigableSet_subSet_21_SBTest {

    @Test
    public void testSubSet() {
        // ----- 1. Normal (unsealed) behavior -------------------------------------------------
        // Backing set with known ordering
        NavigableSet<Integer> backing = new TreeSet<>(Arrays.asList(1, 2, 3, 4, 5, 6));
        // Supplier that reports the set is NOT sealed
        BooleanSupplier notSealed = () -> false;

        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(backing, notSealed);

        // Create a subset view: [2,5)  -> 2,3,4
        NavigableSet<Integer> sub = set.subSet(2, true, 5, false);

        // Verify the returned object is a SealableNavigableSet
        assertTrue("subSet should be a SealableNavigableSet", sub instanceof SealableNavigableSet);

        // Verify the contents are exactly 2,3,4
        List<Integer> expected = Arrays.asList(2, 3, 4);
        assertEquals("Subset contents are incorrect", expected, new ArrayList<>(sub));

        // Mutations on the subset must affect the original set (view semantics)
        assertTrue("Removing element 3 from subset should succeed", sub.remove(3));
        assertFalse("Original set should no longer contain 3", set.contains(3));
        assertFalse("Subset should no longer contain 3", sub.contains(3));

        // Adding an element that lies inside the range should succeed
        assertTrue("Adding element 3 back should succeed", sub.add(3));
        assertTrue("Original set should now contain 3 again", set.contains(3));

        // Adding an element outside the defined range must throw IllegalArgumentException
        try {
            sub.add(5); // 5 is the exclusive upper bound
            fail("Adding element equal to exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- 2. Sealed behavior -------------------------------------------------------------
        // Supplier that reports the set is sealed
        BooleanSupplier sealed = () -> true;
        SealableNavigableSet<Integer> sealedSet = new SealableNavigableSet<>(backing, sealed);
        NavigableSet<Integer> sealedSub = sealedSet.subSet(2, true, 5, false);

        // Any mutating operation on a sealed subset must fail with IllegalStateException
        try {
            sealedSub.add(2);
            fail("Adding to a sealed subset should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        try {
            sealedSub.remove(2);
            fail("Removing from a sealed subset should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        // Non‑mutating operations must still work
        assertTrue("Sealed subset should still report containment correctly", sealedSub.contains(2));
        assertEquals("Sealed subset size should be correct", 3, sealedSub.size());
    }
}
