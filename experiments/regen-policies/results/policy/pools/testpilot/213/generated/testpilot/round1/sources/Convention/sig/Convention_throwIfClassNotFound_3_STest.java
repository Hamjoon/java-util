package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Convention#throwIfClassNotFound(String, ClassLoader)}.
 */
public class Convention_throwIfClassNotFound_3_STest {

    @Test
    public void testThrowIfClassNotFound() {
        // -----------------------------------------------------------------
        // 1) A class that definitely exists – the method must return silently.
        // -----------------------------------------------------------------
        try {
            Convention.throwIfClassNotFound(
                    "java.lang.String",
                    Thread.currentThread().getContextClassLoader());
        } catch (Throwable t) {
            fail("No exception expected for an existing class, but got: " + t);
        }

        // -----------------------------------------------------------------
        // 2) A class that does NOT exist – the method must throw an exception.
        //    The exact type is not part of the public contract, so we accept
        //    either ClassNotFoundException or IllegalArgumentException.
        // -----------------------------------------------------------------
        String missingClass = "com.this.does.not.Exist";
        try {
            Convention.throwIfClassNotFound(missingClass,
                    Thread.currentThread().getContextClassLoader());
            fail("Expected an exception for a missing class, but none was thrown.");
        } catch (Throwable t) {
            // Verify that the thrown type is one of the expected ones.
            assertTrue("Unexpected exception type: " + t,
                    t instanceof ClassNotFoundException || t instanceof IllegalArgumentException);
            // Verify that the message mentions the missing class name.
            assertThat(t.getMessage(), Matchers.containsString(missingClass));
        }
    }
}
