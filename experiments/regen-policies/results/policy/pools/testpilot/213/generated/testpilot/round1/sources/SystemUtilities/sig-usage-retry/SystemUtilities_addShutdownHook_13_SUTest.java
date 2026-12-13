package com.cedarsoftware.util;

import com.cedarsoftware.util.SystemUtilities;
import org.junit.Test;

/**
 * Tests for {@link SystemUtilities#addShutdownHook(Runnable)}.
 *
 * The contract of {@code addShutdownHook} specifies that a {@code null}
 * argument is not allowed.  The current implementation throws an
 * {@link IllegalArgumentException} when {@code null} is supplied, so the
 * test must expect that exception.
 */
public class SystemUtilities_addShutdownHook_13_SUTest {

    @Test(expected = IllegalArgumentException.class)
    public void testAddShutdownHook() {
        // Passing a null Runnable must throw IllegalArgumentException according to the current implementation.
        SystemUtilities.addShutdownHook(null);
    }
}
