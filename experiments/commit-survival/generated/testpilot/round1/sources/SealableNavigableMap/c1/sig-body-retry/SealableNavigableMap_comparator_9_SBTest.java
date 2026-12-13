package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableMap;
import org.junit.Test;

import java.util.Comparator;
import java.util.NavigableMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class SealableNavigableMap_comparator_9_SBTest {

    @Test
    public void testComparator() {
        // 1. Verify that a custom comparator supplied to the underlying TreeMap
        //    is returned unchanged by SealableNavigableMap.comparator()
        Comparator<String> reverseComparator = (a, b) -> b.compareTo(a);
        NavigableMap<String, Integer> treeWithComparator = new TreeMap<>(reverseComparator);
        // Explicitly specify the generic type arguments for the constructor
        SealableNavigableMap<String, Integer> sealableWithComparator = new SealableNavigableMap<String, Integer>(treeWithComparator);
        assertSame(
                "The comparator should be the same instance supplied to the underlying map",
                reverseComparator,
                sealableWithComparator.comparator()
        );

        // 2. Verify that when the underlying map uses natural ordering (i.e., no comparator),
        //    SealableNavigableMap.comparator() returns null.
        NavigableMap<Integer, String> naturalTree = new TreeMap<>(); // natural ordering, comparator == null
        // Explicitly specify the generic type arguments for the constructor
        SealableNavigableMap<Integer, String> sealableNatural = new SealableNavigableMap<Integer, String>(naturalTree);
        assertNull(
                "Comparator should be null when the underlying map uses natural ordering",
                sealableNatural.comparator()
        );
    }
}
