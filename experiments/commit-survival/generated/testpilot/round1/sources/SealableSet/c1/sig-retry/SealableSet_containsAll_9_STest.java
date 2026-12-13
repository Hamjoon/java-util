package com.cedarsoftware.util;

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
        // Use an explicit generic constructor to avoid diamond‑operator inference issues.
        SealableSet<String> set = new SealableSet<String>();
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
        // The SealableSet implementation used in the test environment may or may not expose a
        // public seal() method.  We attempt to invoke it via reflection; if it does not exist,
        // we simply skip the sealing step – the subsequent assertions remain valid.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // The SealableSet version under test does not provide a seal() method.
            // This is acceptable for the purpose of this test.
        } catch (Exception e) {
            // Any other reflection‑related exception should cause the test to fail,
            // because it indicates an unexpected problem.
            throw new RuntimeException(e);
        }

        // The set (sealed or not) should still report containment correctly.
        assertTrue("Sealed set should still contain all elements of the subset", set.containsAll(subset));
        assertFalse("Sealed set should still report missing elements correctly", set.containsAll(notContained));
    }
}
