package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_forName_5_SBTest {

    @Test
    public void testForName() {
        // 1. Null name should return null
        assertNull(ClassUtilities.forName(null, getClass().getClassLoader()));

        // 2. Empty name should return null
        assertNull(ClassUtilities.forName("", getClass().getClassLoader()));

        // 3. Valid class name should return the correct Class object
        assertEquals(String.class, ClassUtilities.forName("java.lang.String", getClass().getClassLoader()));

        // 4. Non‑existent class name should return null (no exception)
        assertNull(ClassUtilities.forName("com.this.does.NotExist", getClass().getClassLoader()));

        // 5. ClassLoader that throws SecurityException should result in a null return value
        ClassLoader securityThrowingLoader = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("simulated security exception");
            }
        };
        // The method is expected to swallow the SecurityException and return null,
        // rather than propagating an IllegalArgumentException.
        assertNull("Expected null when ClassLoader throws SecurityException",
                ClassUtilities.forName("java.lang.String", securityThrowingLoader));
    }
}
