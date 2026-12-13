package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_6_SBDUTest {

    @Test
    public void testForName() {
        // 1. Normal lookup – should return the correct Class object.
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", cl);
        assertEquals("java.lang.String should resolve to String.class", String.class, stringClass);

        // 2. Empty or null name – should return null.
        assertNull("Empty name should return null", ClassUtilities.forName("", cl));
        assertNull("Null name should return null", ClassUtilities.forName(null, cl));

        // 3. Non‑existent class – should return null (no exception).
        assertNull("Unknown class should return null", ClassUtilities.forName("com.this.does.NotExist", cl));

        // 4. ClassLoader that throws SecurityException – should be wrapped in IllegalArgumentException.
        ClassLoader securityThrowingLoader = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                throw new SecurityException("Access denied for " + name);
            }
        };
        try {
            ClassUtilities.forName("java.lang.Integer", securityThrowingLoader);
            fail("Expected IllegalArgumentException due to SecurityException from ClassLoader");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains("java.lang.Integer"));
            assertTrue("Cause should be a SecurityException",
                    e.getCause() instanceof SecurityException);
        }
    }
}
