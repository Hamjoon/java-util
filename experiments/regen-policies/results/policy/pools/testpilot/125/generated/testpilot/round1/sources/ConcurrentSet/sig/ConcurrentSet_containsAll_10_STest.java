package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentSet_containsAll_10_STest {

    @Test
    public void testContainsAll() {
        // Prepare a ConcurrentSet with several elements, including a null.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        set.add(null);

        // 1. Collection that is fully contained in the set.
        Collection<String> fullyContained = Arrays.asList("alpha", "beta");
        assertTrue("Set should contain all elements of fullyContained", set.containsAll(fullyContained));

        // 2. Collection that contains an element not present in the set.
        Collection<String> partiallyMissing = Arrays.asList("alpha", "delta");
        assertFalse("Set should not contain all elements of partiallyMissing", set.containsAll(partiallyMissing));

        // 3. Empty collection – should always return true.
        Collection<String> empty = Collections.emptyList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));

        // 4. Collection that includes null – set does contain null, so should return true.
        Collection<String> containsNull = Arrays.asList(null, "gamma");
        assertTrue("Set should contain all elements including null", set.containsAll(containsNull));

        // 5. Collection that includes null but set does not contain null (remove it first).
        set.remove(null);
        Collection<String> nullNotInSet = Collections.singletonList(null);
        assertFalse("Set should not contain null after it was removed", set.containsAll(nullNotInSet));

        // 6. Passing a null collection should throw NullPointerException.
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
