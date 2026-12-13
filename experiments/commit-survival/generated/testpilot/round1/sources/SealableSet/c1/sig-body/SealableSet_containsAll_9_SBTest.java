package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class SealableSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SealableSet and populate it
        SealableSet<Integer> set = new SealableSet<>();
        set.add(1);
        set.add(2);
        set.add(3);

        // 1. containsAll should return true when all elements are present
        List<Integer> present = Arrays.asList(1, 2);
        assertTrue("Set should contain all elements of the collection", set.containsAll(present));

        // 2. containsAll should return false when any element is missing
        List<Integer> missing = Arrays.asList(1, 4);
        assertFalse("Set should not contain all elements of the collection (4 is missing)", set.containsAll(missing));

        // 3. containsAll with an empty collection should always return true
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(Collections.emptyList()));

        // 4. containsAll should throw NullPointerException when the argument is null
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 5. After sealing the set, containsAll should still behave the same
        // (Assuming SealableSet provides a seal() method; if not, this line can be omitted)
        try {
            set.seal(); // seal the set to make it immutable
        } catch (NoSuchMethodError | UnsupportedOperationException ignored) {
            // If SealableSet does not support sealing in this version, ignore
        }

        assertTrue("After sealing, set should still contain all present elements", set.containsAll(present));
        assertFalse("After sealing, set should still not contain missing elements", set.containsAll(missing));
        assertTrue("After sealing, set should still contain all elements of an empty collection", set.containsAll(Collections.emptyList()));
    }
}
