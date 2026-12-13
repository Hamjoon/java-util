package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code isCaseInsensitive()} method of {@link CompactCILinkedSet}.
 * The method is accessed via a simple subclass that exposes it as public.
 */
public class CompactCILinkedSet_isCaseInsensitive_2_SBTest {

    /**
     * Subclass that makes the protected {@code isCaseInsensitive()} method public for testing.
     */
    private static class TestableCompactCILinkedSet extends CompactCILinkedSet {
        @Override
        public boolean isCaseInsensitive() {
            // Call the protected implementation in the superclass.
            return super.isCaseInsensitive();
        }
    }

    @Test
    public void testIsCaseInsensitive() {
        // Arrange
        TestableCompactCILinkedSet set = new TestableCompactCILinkedSet();

        // Act
        boolean result = set.isCaseInsensitive();

        // Assert
        assertTrue("CompactCILinkedSet should be case‑insensitive", result);
        // Also demonstrate Hamcrest usage as the imports are present.
        assertThat("Hamcrest matcher confirms true", result, Matchers.is(true));
    }
}
