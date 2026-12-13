package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_containsAll_8_STest {

    @Test
    public void testContainsAll() {
        // Prepare a CompactSet with some elements, including a null element
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add(null);

        // 1. Sub‑set collection – should return true
        Collection<String> subSet = Arrays.asList("alpha", "beta");
        assertTrue("Set should contain all elements of its subset", set.containsAll(subSet));

        // 2. Superset collection – should return false
        Collection<String> superSet = Arrays.asList("alpha", "beta", "gamma");
        assertFalse("Set should not contain all elements of a superset", set.containsAll(superSet));

        // 3. Collection containing null that is present in the set – should return true
        Collection<String> withNullPresent = Arrays.asList("alpha", null);
        assertTrue("Set should contain null when it is present", set.containsAll(withNullPresent));

        // 4. Collection containing null that is NOT present in the set – should return false
        Collection<String> withNullAbsent = Arrays.asList(null, "gamma");
        assertFalse("Set should not contain null when it is absent", set.containsAll(withNullAbsent));

        // 5. Empty collection – per Set contract, should always return true
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));

        // 6. Null collection argument – should throw NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when argument collection is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
