package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_6_SUTest {

    @Test
    public void testForName() {
        // Arrange: obtain a known class loader (the one that loaded this test class)
        ClassLoader loader = ClassUtilities_forName_6_SUTest.class.getClassLoader();

        // Act & Assert: a valid class name should be resolved to the correct Class object
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", loader);
        assertEquals(java.util.ArrayList.class, arrayListClass);

        // Act & Assert: an invalid class name should either return null or throw a RuntimeException
        // whose cause is a ClassNotFoundException. The test accepts either behaviour.
        Class<?> missingClass = null;
        try {
            missingClass = ClassUtilities.forName("non.existent.FooBar", loader);
        } catch (RuntimeException e) {
            // The implementation may wrap the ClassNotFoundException in a RuntimeException.
            assertNotNull("RuntimeException should have a cause", e.getCause());
            assertTrue("Cause should be a ClassNotFoundException",
                    e.getCause() instanceof ClassNotFoundException);
        }
        // If the method returns null instead of throwing, verify that as well.
        assertNull("Class should be null when the name cannot be resolved", missingClass);
    }
}
