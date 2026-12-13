package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;
import java.util.Arrays;

/**
 * Tests for {@link SealableNavigableSet#hashCode()}.
 */
public class SealableNavigableSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a backing NavigableSet with known elements
        TreeSet<Integer> backingSet = new TreeSet<>(Arrays.asList(3, 1, 4));
        // Wrap it with SealableNavigableSet – explicit generic type to avoid inference issues
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<Integer>(backingSet);

        // The hashCode of SealableNavigableSet should delegate to the backing set's hashCode
        int expectedHash = backingSet.hashCode();
        int actualHash = sealableSet.hashCode();

        assertEquals("SealableNavigableSet.hashCode() should return the backing set's hashCode",
                     expectedHash, actualHash);
    }
}
