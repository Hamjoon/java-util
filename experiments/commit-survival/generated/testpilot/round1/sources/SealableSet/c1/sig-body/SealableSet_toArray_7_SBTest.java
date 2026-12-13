package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code toArray()} method of {@link SealableSet}.
 */
public class SealableSet_toArray_7_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableSet and populate it with distinct elements.
        SealableSet<String> set = new SealableSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Verify that toArray returns an array containing exactly the inserted elements,
        // regardless of order (Set does not guarantee ordering).
        Object[] firstArray = set.toArray();
        assertThat(firstArray, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Seal the set and verify that toArray still works after sealing.
        set.seal();
        Object[] sealedArray = set.toArray();
        assertThat(sealedArray, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Ensure the returned array is a copy: mutating it must not affect the set.
        sealedArray[0] = "delta";
        assertTrue("Original element should still be present after mutating the array",
                set.contains("alpha"));
        assertFalse("Mutated value must not be present in the set", set.contains("delta"));
    }
}
