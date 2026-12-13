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

        // Act & Assert: an invalid class name should result in a RuntimeException whose cause is ClassNotFoundException
        try {
            ClassUtilities.forName("non.existent.FooBar", loader);
            fail("Expected a RuntimeException for a non‑existent class name");
        } catch (RuntimeException e) {
            assertNotNull("RuntimeException should have a cause", e.getCause());
            assertTrue("Cause should be a ClassNotFoundException",
                    e.getCause() instanceof ClassNotFoundException);
        }
    }
}
