package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Convention_throwIfClassNotFound_3_SBTest {

    @Test
    public void testThrowIfClassNotFound() {
        // 1. Valid class name with a non‑null loader should NOT throw.
        Convention.throwIfClassNotFound("java.lang.String", this.getClass().getClassLoader());

        // 2. Null fullyQualifiedClassName should throw IllegalArgumentException with the correct message.
        try {
            Convention.throwIfClassNotFound(null, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("fully qualified ClassName cannot be null or empty"));
        }

        // 3. Empty fullyQualifiedClassName should throw IllegalArgumentException with the correct message.
        try {
            Convention.throwIfClassNotFound("", this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("fully qualified ClassName cannot be null or empty"));
        }

        // 4. Null ClassLoader should throw IllegalArgumentException with the correct message.
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null ClassLoader");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("loader cannot be null"));
        }

        // 5. Unknown class name should throw IllegalArgumentException with the expected message.
        String bogusName = "com.nonexistent.FooBarBaz";
        try {
            Convention.throwIfClassNotFound(bogusName, this.getClass().getClassLoader());
            fail("Expected IllegalArgumentException for unknown class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("Unknown class: "),
                            Matchers.containsString(bogusName),
                            Matchers.containsString("was not found.")
                    ));
        }
    }
}
