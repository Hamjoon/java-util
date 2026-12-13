package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SystemUtilities#hasAvailableMemory(long)}.
 *
 * The test verifies that the method returns {@code true} for a requirement that is
 * trivially satisfied (e.g., {@code 0} bytes) and {@code false} for an
 * impossibly large requirement (e.g., {@code Long.MAX_VALUE} bytes). These
 * edge‑case checks are sufficient to confirm that the method correctly queries
 * the JVM's memory information without needing to mock {@link Runtime}, which
 * is a final class and cannot be easily mocked.
 */
public class SystemUtilities_hasAvailableMemory_10_STest {

    @Test
    public void testHasAvailableMemory() {
        // A requirement of zero bytes should always be satisfied.
        assertTrue("Zero bytes should be reported as available", SystemUtilities.hasAvailableMemory(0L));

        // A requirement larger than any realistic JVM heap should be reported as unavailable.
        // Long.MAX_VALUE is far beyond any possible heap size.
        assertFalse("An excessively large memory request should be reported as unavailable",
                SystemUtilities.hasAvailableMemory(Long.MAX_VALUE));
    }
}
