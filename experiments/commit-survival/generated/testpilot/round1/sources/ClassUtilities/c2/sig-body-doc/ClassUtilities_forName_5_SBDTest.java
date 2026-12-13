package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_forName_5_SBDTest {

    @Test
    public void testForName() {
        // Normal lookup – should return the actual Class object.
        ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
        assertEquals(String.class, ClassUtilities.forName("java.lang.String", contextLoader));

        // Null and empty strings – should return null.
        assertNull(ClassUtilities.forName(null, contextLoader));
        assertNull(ClassUtilities.forName("", contextLoader));

        // Non‑existent class – should also return null.
        assertNull(ClassUtilities.forName("com.this.does.not.Exist", contextLoader));

        // ClassLoader that throws SecurityException – should be wrapped in IllegalArgumentException.
        ClassLoader securityThrowingLoader = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("Access denied for testing");
            }
        };

        try {
            ClassUtilities.forName("java.lang.String", securityThrowingLoader);
            fail("Expected IllegalArgumentException due to SecurityException from ClassLoader");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Security exception"));
        }
    }
}
