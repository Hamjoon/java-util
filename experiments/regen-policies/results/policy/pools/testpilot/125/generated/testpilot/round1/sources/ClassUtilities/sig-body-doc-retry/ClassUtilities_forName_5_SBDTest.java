package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_5_SBDTest {

    @Test
    public void testForName() {
        // 1. Normal class loading using the system class loader.
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", ClassLoader.getSystemClassLoader());
        assertEquals(String.class, stringClass);

        // 2. Null name should return null.
        assertNull(ClassUtilities.forName(null, ClassLoader.getSystemClassLoader()));

        // 3. Empty name should return null.
        assertNull(ClassUtilities.forName("", ClassLoader.getSystemClassLoader()));

        // 4. Non‑existent class should return null (no exception should be thrown).
        assertNull(ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", ClassLoader.getSystemClassLoader()));

        // 5. Simulate a SecurityException from the ClassLoader.
        ClassLoader securityThrowingLoader = new ClassLoader() {
            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if ("com.cedarsoftware.util.SecurityTest".equals(name)) {
                    throw new SecurityException("simulated security exception");
                }
                return super.loadClass(name);
            }
        };

        try {
            ClassUtilities.forName("com.cedarsoftware.util.SecurityTest", securityThrowingLoader);
            fail("Expected IllegalArgumentException due to SecurityException from the ClassLoader");
        } catch (IllegalArgumentException e) {
            // Verify that the cause is a SecurityException and the message contains the class name.
            assertTrue(e.getCause() instanceof SecurityException);
            assertTrue(e.getMessage().contains("com.cedarsoftware.util.SecurityTest"));
        }

        // 6. Verify that a mocked ClassLoader returning null also results in null.
        ClassLoader mockLoader = Mockito.mock(ClassLoader.class);
        // Configure the mock to throw ClassNotFoundException for any class name.
        Mockito.doThrow(new ClassNotFoundException()).when(mockLoader).loadClass(Mockito.anyString());
        assertNull(ClassUtilities.forName("any.UnknownClass", mockLoader));
    }
}
