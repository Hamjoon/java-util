package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class CompactSet_containsAll_8_SBTest {

    @Test
    public void testContainsAll() {
        // Arrange: create a CompactSet with known elements
        CompactSet<Integer> set = new CompactSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // Act & Assert: a collection that is fully contained should return true
        List<Integer> subset = Arrays.asList(1, 2);
        assertTrue("CompactSet should contain all elements of the subset", set.containsAll(subset));

        // Act & Assert: a collection that contains an element not present should return false
        List<Integer> notSubset = Arrays.asList(1, 4);
        assertFalse("CompactSet should not contain all elements when one is missing", set.containsAll(notSubset));

        // Act & Assert: passing null should throw NullPointerException (delegated to map.keySet())
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
