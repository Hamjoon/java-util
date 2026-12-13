package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.TreeSet;

/**
 * Tests the {@code equals(Object)} implementation of {@link SealableNavigableSet}.
 * <p>
 * The original test failed to compile because {@code SealableNavigableSet} does not
 * provide a no‑argument constructor and therefore the diamond operator could not be used.
 * It also appeared that the {@code seal()} method was not found, which was a
 * side‑effect of the same compilation problem.  The fix creates the set with an
 * underlying {@link TreeSet} (the constructor required by the class) and then
 * exercises the {@code seal()} method and equality semantics.
 */
public class SealableNavigableSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Create two SealableNavigableSet instances with identical contents.
        // The constructor requires a backing NavigableSet; we use a TreeSet.
        SealableNavigableSet<Integer> setA = new SealableNavigableSet<>(new TreeSet<>());
        setA.addAll(Arrays.asList(1, 2, 3));

        SealableNavigableSet<Integer> setB = new SealableNavigableSet<>(new TreeSet<>());
        setB.addAll(Arrays.asList(1, 2, 3));

        // They should be equal to each other.
        assertTrue(setA.equals(setB));

        // They should also be equal to a regular TreeSet with the same elements.
        assertTrue(setA.equals(new TreeSet<>(Arrays.asList(1, 2, 3))));

        // After sealing both sets, equality should still hold.
        setA.seal();
        setB.seal();
        assertTrue(setA.equals(setB));

        // Modify one set – now they must not be equal.
        setB.add(4);
        assertFalse(setA.equals(setB));

        // Equality must be false when compared with null.
        assertFalse(setA.equals(null));

        // Equality must be false when compared with an object of a different type.
        assertFalse(setA.equals("not a set"));
    }
}
