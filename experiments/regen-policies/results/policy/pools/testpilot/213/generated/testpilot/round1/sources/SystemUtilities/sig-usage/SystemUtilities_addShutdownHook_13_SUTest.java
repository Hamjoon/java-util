package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 *
 * The contract of {@code addShutdownHook} specifies that a {@code null}
 * argument is not allowed and should result in a {@code NullPointerException}.
 * This test verifies that behaviour.
 */
public class SystemUtilities_addShutdownHook_13_SUTest {

    @Test(expected = NullPointerException.class)
    public void testAddShutdownHook() {
        // Passing a null Runnable must throw NPE according to the API contract.
        SystemUtilities.addShutdownHook(null);
    }
}
