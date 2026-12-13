package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Tests the {@code contains(Object)} method of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Arrange – create a backing NavigableSet and wrap it with SealableNavigableSet
        TreeSet<Integer> backing = new TreeSet<>();
        // Explicitly specify the generic type on the constructor to avoid diamond inference issues
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(backing);

        // Act – populate the set
        set.add(1);
        set.add(2);
        set.add(3);

        // Assert – elements that were added are reported as present
        assertTrue("Set should contain 1", set.contains(1));
        assertTrue("Set should contain 2", set.contains(2));
        assertTrue("Set should contain 3", set.contains(3));

        // Assert – elements that were not added are reported as absent
        assertFalse("Set should not contain 4", set.contains(4));
        assertFalse("Set should not contain -1", set.contains(-1));

        // Assert – a value of an incompatible type is reported as absent
        assertFalse("Set should not contain a String", set.contains("1"));
    }
}
