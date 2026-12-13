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

        // 5. ClassLoader that throws SecurityException should cause IllegalArgumentException
        ClassLoader securityThrowingLoader = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("simulated security exception");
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
