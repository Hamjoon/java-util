package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Convention_throwIfClassNotFound_3_SBTest {

    @Test
    public void testThrowIfClassNotFound() {
        // Positive case: a known class should not cause an exception.
        Convention.throwIfClassNotFound("java.lang.String", Thread.currentThread().getContextClassLoader());

        // Negative case: an unknown class should cause IllegalArgumentException with the expected message.
        try {
            Convention.throwIfClassNotFound("com.cedarsoftware.util.DoesNotExist", Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for unknown class");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unknown class"));
        }

        // Null class name should trigger validation and throw IllegalArgumentException.
        try {
            Convention.throwIfClassNotFound(null, Thread.currentThread().getContextClassLoader());
            fail("Expected IllegalArgumentException for null class name");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("cannot be null or empty"));
        }

        // Null ClassLoader should trigger validation and throw IllegalArgumentException.
        try {
            Convention.throwIfClassNotFound("java.lang.String", null);
            fail("Expected IllegalArgumentException for null loader");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("loader cannot be null"));
        }
    }
}
