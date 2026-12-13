package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toString_16_SBTest {

    @Test
    public void testToString() {
        // Empty set should produce an empty list representation
        CaseInsensitiveSet emptySet = new CaseInsensitiveSet();
        assertEquals("[]", emptySet.toString());

        // Populate the set with case‑variant strings
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, different case

        // Verify size reflects case‑insensitive uniqueness
        assertEquals(2, set.size());

        // The toString should reflect the underlying map's keySet order and original case
        String expected = "[Apple, banana]";
        assertThat(set.toString(), Matchers.is(expected));
    }
}
