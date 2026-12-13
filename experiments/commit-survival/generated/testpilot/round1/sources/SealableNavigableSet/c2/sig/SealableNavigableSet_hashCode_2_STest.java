package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;
import java.util.Arrays;

/**
 * Tests for {@link SealableNavigableSet#hashCode()}.
 */
public class SealableNavigableSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create a SealableNavigableSet with a few elements
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());
        set.addAll(Arrays.asList(1, 2, 3));

        // Capture the hash code before sealing
        int hashBeforeSeal = set.hashCode();

        // A different instance with the same elements must have the same hash code
        SealableNavigableSet<Integer> other = new SealableNavigableSet<>(new TreeSet<>());
        other.addAll(Arrays.asList(3, 2, 1)); // order does not matter for Set hashCode
        assertEquals("Hash codes of equal sets must match", hashBeforeSeal, other.hashCode());

        // Seal the original set and verify the hash code does not change
        set.seal();
        int hashAfterSeal = set.hashCode();
        assertEquals("Hash code must remain stable after sealing", hashBeforeSeal, hashAfterSeal);

        // Modifying the set before sealing should affect the hash code
        SealableNavigableSet<Integer> mutable = new SealableNavigableSet<>(new TreeSet<>());
        mutable.addAll(Arrays.asList(1, 2, 3));
        int hashOriginal = mutable.hashCode();
        mutable.add(4); // change the contents
        int hashModified = mutable.hashCode();
        assertNotEquals("Hash code must change when the set contents change", hashOriginal, hashModified);
    }
}
