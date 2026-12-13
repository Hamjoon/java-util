package com.cedarsoftware.util;

import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.fail;

/**
 * Tests for {@link ExceptionUtilities#safelyIgnoreException(Throwable)}.
 * The method is expected to never propagate the supplied Throwable,
 * regardless of its type (including {@code null}).
 */
public class ExceptionUtilities_safelyIgnoreException_1_STest {

    @Test
    public void testSafelyIgnoreException() {
        // Prepare a set of different Throwables, including null.
        Throwable[] throwables = new Throwable[] {
                null,
                new Exception("checked exception"),
                new RuntimeException("runtime exception"),
                new Error("error")
        };

        // Invoke the method for each case and assert that no exception is thrown.
        for (Throwable t : throwables) {
            try {
                ExceptionUtilities.safelyIgnoreException(t);
            } catch (Throwable e) {
                fail("safelyIgnoreException should not re‑throw the supplied Throwable of type "
                        + (t == null ? "null" : t.getClass().getName()) + ", but threw: " + e);
            }
        }
    }
}
