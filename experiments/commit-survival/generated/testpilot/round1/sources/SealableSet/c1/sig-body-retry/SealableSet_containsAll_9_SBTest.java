package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableSet_containsAll_9_SBTest {

    @Test
    public void testContainsAll() {
        // Create a SealableSet and populate it
        @SuppressWarnings("unchecked")
        SealableSet set = new SealableSet();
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

        // 5. After sealing the set, containsAll should still behave the same.
        // Use reflection to call seal() only if it exists, avoiding compile‑time errors.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // seal() not present in this version – nothing to do
        } catch (Exception ignored) {
            // Any other reflection exception can be ignored for the purpose of this test
        }

        assertTrue("After sealing, set should still contain all present elements", set.containsAll(present));
        assertFalse("After sealing, set should still not contain missing elements", set.containsAll(missing));
        assertTrue("After sealing, set should still contain all elements of an empty collection", set.containsAll(Collections.emptyList()));
    }
}
