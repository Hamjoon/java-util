package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Convention_throwIfClassNotFound_3_STest {

    @Test
    public void testThrowIfClassNotFound() {
        // Use the current thread's context class loader for the test
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // 1. A known class should NOT cause an exception
        Convention.throwIfClassNotFound("java.lang.String", loader);

        // 2. An unknown class should cause an IllegalArgumentException (as defined by Convention)
        try {
            Convention.throwIfClassNotFound("com.nonexistent.FooBar", loader);
            fail("Expected IllegalArgumentException to be thrown for a missing class");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the missing class name
            assertThat(e.getMessage(), Matchers.containsString("com.nonexistent.FooBar"));
        }
    }
}
