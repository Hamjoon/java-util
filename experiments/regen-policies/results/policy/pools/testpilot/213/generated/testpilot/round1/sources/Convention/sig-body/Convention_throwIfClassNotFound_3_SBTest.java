package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Convention#throwIfClassNotFound(String, ClassLoader)}.
 * The single test method verifies the method's behavior for:
 * <ul>
 *   <li>a valid class name (no exception)</li>
 *   <li>null or empty class name (IllegalArgumentException)</li>
 *   <li>null ClassLoader (IllegalArgumentException)</li>
 *   <li>non‑existent class name (IllegalArgumentException)</li>
 * </ul>
 */
public class Convention_throwIfClassNotFound_3_SBTest {

    @Test
    public void testThrowIfClassNotFound() {
        // -----------------------------------------------------------------
        // 1. Valid class name – should complete without throwing.
        // -----------------------------------------------------------------
        Convention.throwIfClassNotFound(
                "java.lang.String",
                Thread.currentThread().getContextClassLoader());

        // -----------------------------------------------------------------
        // 2. Null class name – expect IllegalArgumentException with proper message.
        // -----------------------------------------------------------------
        try {
            Convention.throwIfClassNotFound(null,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("fully qualified ClassName cannot be null or empty"));
        }

        // -----------------------------------------------------------------
        // 3. Empty class name – expect IllegalArgumentException with proper message.
        // -----------------------------------------------------------------
        try {
            Convention.throwIfClassNotFound("",
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("fully qualified ClassName cannot be null or empty"));
        }

        // -----------------------------------------------------------------
        // 4. Null ClassLoader – expect IllegalArgumentException with proper message.
        // -----------------------------------------------------------------
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null ClassLoader");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("loader cannot be null"));
        }

        // -----------------------------------------------------------------
        // 5. Non‑existent class – expect IllegalArgumentException indicating unknown class.
        // -----------------------------------------------------------------
        try {
            Convention.throwIfClassNotFound(
                    "com.cedarsoftware.util.DoesNotExist",
                    Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Unknown class"));
        }
    }
}
