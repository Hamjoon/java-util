package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_6_SBUTest {

    @Test
    public void testForName() {
        // 1. Normal lookup – should return the correct Class object.
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", null);
        assertNotNull("ArrayList class should be found", arrayListClass);
        assertEquals("Returned class should be java.util.ArrayList", java.util.ArrayList.class, arrayListClass);

        // 2. Empty string – should return null.
        assertNull("Empty class name should return null", ClassUtilities.forName("", null));
        assertNull("Blank class name should return null", ClassUtilities.forName("   ", null));

        // 3. Non‑existent class – should return null (no exception).
        assertNull("Non‑existent class should return null", ClassUtilities.forName("com.cedarsoftware.fake.DoesNotExist", null));

        // 4. SecurityException from the ClassLoader – should be wrapped in IllegalArgumentException.
        ClassLoader securityThrowingLoader = Mockito.mock(ClassLoader.class);
        // Use doThrow to avoid the need to declare ClassNotFoundException (checked exception in loadClass signature)
        Mockito.doThrow(new SecurityException("simulated security exception"))
               .when(securityThrowingLoader).loadClass(Mockito.anyString());

        try {
            ClassUtilities.forName("java.util.HashMap", securityThrowingLoader);
            fail("Expected IllegalArgumentException due to SecurityException from ClassLoader");
        } catch (IllegalArgumentException e) {
            assertTrue("Cause should be SecurityException", e.getCause() instanceof SecurityException);
            assertEquals("Exception message should contain class name",
                         "Security exception, classForName() call on: java.util.HashMap", e.getMessage());
        }
    }
}
