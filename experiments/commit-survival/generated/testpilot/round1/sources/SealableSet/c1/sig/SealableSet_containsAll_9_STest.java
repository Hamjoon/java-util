package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link SealableSet#containsAll(java.util.Collection)}.
 */
public class SealableSet_containsAll_9_STest {

    @Test
    public void testContainsAll() {
        // Create a SealableSet and populate it with a few values, including null.
        SealableSet<String> set = new SealableSet<>();
        set.add("alpha");
        set.add("beta");
        set.add(null);

        // 1. Sub‑set collection – should return true.
        List<String> subset = Arrays.asList("alpha", "beta");
        assertTrue("Set should contain all elements of the subset", set.containsAll(subset));

        // 2. Collection containing an element not present – should return false.
        List<String> notContained = Arrays.asList("alpha", "gamma");
        assertFalse("Set should not contain all elements when one is missing", set.containsAll(notContained));

        // 3. Empty collection – per Set contract, should always return true.
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));

        // 4. Collection that includes null – should return true because the set contains null.
        List<String> withNull = Arrays.asList((String) null, "beta");
        assertTrue("Set should contain null when null is present", set.containsAll(withNull));

        // 5. After sealing the set, containsAll must still behave correctly.
        set.seal(); // make the set immutable
        assertTrue("Sealed set should still contain all elements of the subset", set.containsAll(subset));
        assertFalse("Sealed set should still report missing elements correctly", set.containsAll(notContained));
    }
}
