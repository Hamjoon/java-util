package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;

import java.util.Comparator;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class SealableNavigableSet_comparator_8_SBTest {

    @Test
    public void testComparator() {
        // 1. Verify that a custom comparator is returned unchanged.
        Comparator<Integer> reverse = Comparator.reverseOrder();
        // Explicitly specify the generic type arguments for the constructor to avoid inference issues.
        SealableNavigableSet<Integer> customSet = new SealableNavigableSet<Integer>(new TreeSet<Integer>(reverse));
        assertSame(
                "The comparator returned should be the same instance supplied to the backing TreeSet",
                reverse,
                customSet.comparator()
        );

        // 2. Verify that a set with natural ordering returns null (TreeSet returns null when using natural order).
        SealableNavigableSet<String> naturalSet = new SealableNavigableSet<String>(new TreeSet<String>());
        assertNull(
                "When the backing set uses natural ordering, comparator() should return null",
                naturalSet.comparator()
        );
    }
}
