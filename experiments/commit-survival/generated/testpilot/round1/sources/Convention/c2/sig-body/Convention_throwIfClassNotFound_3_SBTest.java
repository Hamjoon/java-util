package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Convention_throwIfClassNotFound_3_SBTest {

    @Test
    public void testThrowIfClassNotFound() {
        // 1. Valid class name – should NOT throw.
        Convention.throwIfClassNotFound("java.lang.String", Convention.class.getClassLoader());

        // 2. Null class name – expect IllegalArgumentException with specific message.
        try {
            Convention.throwIfClassNotFound(null, Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("fully qualified ClassName cannot be null or empty"));
        }

        // 3. Empty class name – expect IllegalArgumentException with same message.
        try {
            Convention.throwIfClassNotFound("", Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException for empty class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("fully qualified ClassName cannot be null or empty"));
        }

        // 4. Null ClassLoader – expect IllegalArgumentException with specific message.
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null ClassLoader");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("loader cannot be null"));
        }

        // 5. Unknown class – expect IllegalArgumentException with message indicating unknown class.
        try {
            Convention.throwIfClassNotFound("com.cedarsoftware.util.NonExistentClass", Convention.class.getClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Unknown class: com.cedarsoftware.util.NonExistentClass was not found."));
        }
    }
}
