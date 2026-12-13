package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#hashCode()}.
 */
public class SealableNavigableSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // 1. An empty SealableNavigableSet should have a hash code of 0 (the contract of Set).
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        assertEquals("Empty set hashCode should be 0", 0, empty.hashCode());

        // 2. Two sets containing the same elements must produce the same hash code,
        //    regardless of the order in which the elements were added.
        SealableNavigableSet<Integer> setA = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        setA.add(1);
        setA.add(2);
        setA.add(3);

        SealableNavigableSet<Integer> setB = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        setB.add(3);
        setB.add(2);
        setB.add(1);

        assertEquals("Sets with identical elements must have identical hashCodes",
                setA.hashCode(), setB.hashCode());

        // 3. Changing the contents of a set must change its hash code.
        int hashBefore = setA.hashCode();
        setA.add(4); // mutate the set
        assertNotEquals("Hash code must change after the set is mutated",
                hashBefore, setA.hashCode());
    }
}
