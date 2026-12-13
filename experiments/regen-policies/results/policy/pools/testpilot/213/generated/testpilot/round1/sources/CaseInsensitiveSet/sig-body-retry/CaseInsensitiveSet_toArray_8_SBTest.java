package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;
import java.util.List;

public class CaseInsensitiveSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // should be considered a duplicate of "Apple"

        // 1. toArray with a zero‑length array – a new array should be created
        String[] zeroLength = set.toArray(new String[0]);
        assertEquals("Set should contain exactly 2 distinct elements", 2, zeroLength.length);
        // Order is not guaranteed, so we check that both expected values are present
        assertThat(zeroLength, arrayContainingInAnyOrder("Apple", "banana"));

        // 2. toArray with a pre‑sized array larger than the set – the same array should be returned
        String[] larger = new String[5];
        // Fill with a sentinel value to ensure we can detect overwriting
        Arrays.fill(larger, "sentinel");
        String[] result = set.toArray(larger);
        assertSame("The supplied array should be returned when it is large enough", larger, result);

        // Verify that the first two slots contain the set elements (order not important)
        List<String> firstTwo = Arrays.asList(result[0], result[1]);
        assertThat(firstTwo, containsInAnyOrder("Apple", "banana"));

        // The element immediately after the last populated slot must be null per the Collection contract
        assertNull("The element after the last populated slot must be null", result[2]);

        // Remaining slots should retain their original sentinel values (they are not required to be null)
        assertEquals("sentinel", result[3]);
        assertEquals("sentinel", result[4]);
    }
}
