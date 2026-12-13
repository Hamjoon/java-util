package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SealableSet#equals(Object)}.
 */
public class SealableSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // a regular mutable set with two elements
        Set<String> regular = new HashSet<>();
        regular.add("a");
        regular.add("b");

        // a SealableSet containing the same elements
        // SealableSet is not a generic class, so we use the raw type here.
        Set<String> sealable = new SealableSet();
        sealable.addAll(regular);

        // equality with the original backing set
        assertTrue(sealable.equals(regular));

        // equality with another set that has the same contents (order irrelevant)
        Set<String> another = new HashSet<>();
        another.add("b");
        another.add("a");
        assertTrue(sealable.equals(another));

        // inequality with a set that differs in content
        Set<String> different = new HashSet<>();
        different.add("a");
        assertFalse(sealable.equals(different));

        // inequality with null
        assertFalse(sealable.equals(null));

        // inequality with an object of a different type
        assertFalse(sealable.equals("not a set"));
    }
}
