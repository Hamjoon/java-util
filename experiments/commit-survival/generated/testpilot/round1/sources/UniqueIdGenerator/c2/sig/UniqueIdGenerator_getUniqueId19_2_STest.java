package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 * The method is expected to return a positive 19‑digit long value that is unique
 * (i.e., successive calls produce different values) and monotonically increasing.
 */
public class UniqueIdGenerator_getUniqueId19_2_STest {

    @Test
    public void testGetUniqueId19() {
        // Obtain two IDs in quick succession
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        // Both IDs should be positive
        assertTrue("First ID should be positive", id1 > 0);
        assertTrue("Second ID should be positive", id2 > 0);

        // IDs should be different
        assertNotEquals("Two successive IDs must differ", id1, id2);

        // IDs should be monotonically increasing (the generator is expected to be time‑based)
        assertTrue("Second ID should be greater than the first", id2 > id1);

        // Verify that the decimal representation has exactly 19 digits
        assertEquals("First ID should have 19 decimal digits",
                19, String.valueOf(id1).length());
        assertEquals("Second ID should have 19 decimal digits",
                19, String.valueOf(id2).length());

        // Additional sanity check using Hamcrest matcher
        assertThat("ID should be a 19‑digit number", id2, Matchers.greaterThan(0L));
    }
}
