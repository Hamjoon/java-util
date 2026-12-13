package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.CoreMatchers.instanceOf;

public class ClassUtilities_forName_6_SBTest {

    @Test
    public void testForName() {
        // Use a valid ClassLoader for the tests (the one that loaded ClassUtilities)
        ClassLoader validLoader = ClassUtilities.class.getClassLoader();

        // 1. Valid class name should return the correct Class object
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", validLoader);
        assertEquals(String.class, stringClass);

        // 2. Empty string should return null
        assertNull(ClassUtilities.forName("", validLoader));

        // 3. Non‑existent class should return null
        assertNull(ClassUtilities.forName("com.cedarsoftware.util.NonExistent", validLoader));

        // 4. A ClassLoader that throws SecurityException should cause an IllegalArgumentException
        ClassLoader securityThrowingLoader = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("Access denied for class: " + name);
            }
        };

        try {
            ClassUtilities.forName("java.lang.String", securityThrowingLoader);
            fail("Expected IllegalArgumentException due to SecurityException from the ClassLoader");
        } catch (IllegalArgumentException e) {
            // Verify the exception message mentions a security problem and the cause is a SecurityException
            assertThat(e.getMessage(), Matchers.containsString("Security exception"));
            assertThat(e.getCause(), instanceOf(SecurityException.class));
        }
    }
}
