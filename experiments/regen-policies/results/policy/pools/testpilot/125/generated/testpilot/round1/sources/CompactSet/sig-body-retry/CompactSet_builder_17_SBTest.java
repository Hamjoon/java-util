package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class CompactSet_builder_17_SBTest {

    @Test
    public void testBuilder() {
        // Obtain two separate builders and ensure they are distinct objects
        CompactSet.Builder<String> builder1 = CompactSet.builder();
        CompactSet.Builder<String> builder2 = CompactSet.builder();
        assertNotSame("Each call to builder() should return a new Builder instance", builder1, builder2);

        // Build a set using the builder, adding duplicate and collection elements.
        // The CompactSet.Builder does not expose a single‑element add() method;
        // instead it provides addAll(Collection<? extends E>) for both single and multiple values.
        List<String> extra = Arrays.asList("c", "d");
        CompactSet<String> set = builder1
                .addAll(Arrays.asList("a", "b", "a")) // duplicate "a" should be ignored
                .addAll(extra)                        // add a collection
                .build();

        // Verify the resulting set
        assertNotNull("Builder should produce a non‑null CompactSet", set);
        assertEquals("CompactSet should contain exactly 4 distinct elements", 4, set.size());
        assertTrue("Set should contain element 'a'", set.contains("a"));
        assertTrue("Set should contain element 'b'", set.contains("b"));
        assertTrue("Set should contain element 'c'", set.contains("c"));
        assertTrue("Set should contain element 'd'", set.contains("d"));
    }
}
