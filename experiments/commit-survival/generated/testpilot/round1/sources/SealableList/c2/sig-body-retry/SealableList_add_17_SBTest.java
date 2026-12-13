package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import org.hamcrest.Matchers;

/**
 * Tests the {@code add(T)} method of {@link SealableList}.
 * The test verifies that:
 * <ul>
 *   <li>Adding an element to an unsealed list succeeds and the element is stored.</li>
 *   <li>Adding an element to a sealed list throws an {@link IllegalStateException}.</li>
 * </ul>
 */
public class SealableList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Arrange: create a SealableList wrapping a mutable ArrayList
        List<String> backing = new ArrayList<>();
        // Explicit generic type argument to avoid inference issues with older Java versions
        SealableList<String> sealable = new SealableList<String>(backing);

        // Act & Assert: adding before sealing works
        boolean added = sealable.add("first");
        assertTrue("add should return true for a successful insertion", added);
        assertEquals("List should contain the added element", 1, sealable.size());
        assertEquals("The stored element should be the one added", "first", sealable.get(0));

        // Seal the list – the seal method is defined in the Sealable interface,
        // so we invoke it via a cast to that interface to avoid compile‑time
        // visibility problems if the concrete class does not expose it directly.
        ((Sealable) sealable).seal();

        // Act & Assert: adding after sealing must throw IllegalStateException
        try {
            sealable.add("second");
            fail("Expected IllegalStateException when adding to a sealed list");
        } catch (IllegalStateException ex) {
            // Expected path – optionally verify the message contains the word "sealed"
            assertThat(ex.getMessage(), Matchers.containsString("sealed"));
        }
    }
}
