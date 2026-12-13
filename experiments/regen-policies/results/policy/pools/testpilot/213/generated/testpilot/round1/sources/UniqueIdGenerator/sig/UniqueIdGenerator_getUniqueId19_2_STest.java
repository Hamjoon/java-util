package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 * The method is expected to return a positive, unique 19‑digit {@code long}
 * value each time it is invoked.
 */
public class UniqueIdGenerator_getUniqueId19_2_STest {

    @Test
    public void testGetUniqueId19() {
        // Obtain two IDs in succession
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        // Both IDs must be positive
        assertThat("First ID should be positive", id1, Matchers.greaterThan(0L));
        assertThat("Second ID should be positive", id2, Matchers.greaterThan(0L));

        // Both IDs must be less than or equal to Long.MAX_VALUE (always true for a long,
        // but kept for clarity and future‑proofing if the implementation changes)
        assertThat("First ID should not exceed Long.MAX_VALUE", id1, Matchers.lessThanOrEqualTo(Long.MAX_VALUE));
        assertThat("Second ID should not exceed Long.MAX_VALUE", id2, Matchers.lessThanOrEqualTo(Long.MAX_VALUE));

        // The IDs must be different – the generator must produce unique values
        assertNotEquals("Two successive IDs must be different", id1, id2);

        // Optional: verify that the IDs are 19‑digit numbers.
        // The smallest 19‑digit positive long is 1_000_000_000_000_000_000L.
        long smallest19Digit = 1_000_000_000_000_000_000L;
        assertThat("First ID should be at least 19 digits", id1, Matchers.greaterThanOrEqualTo(smallest19Digit));
        assertThat("Second ID should be at least 19 digits", id2, Matchers.greaterThanOrEqualTo(smallest19Digit));
    }
}
