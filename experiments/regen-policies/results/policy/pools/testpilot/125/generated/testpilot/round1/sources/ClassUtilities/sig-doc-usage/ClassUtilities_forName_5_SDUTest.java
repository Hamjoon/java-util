package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_5_SDUTest {

    @Test
    public void testForName() {
        // Arrange: obtain a class loader (use the current thread's context loader)
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Act & Assert: a known class should be resolved correctly
        Class<?> arrayListClass = ClassUtilities.forName("java.util.ArrayList", loader);
        assertNotNull("ClassUtilities.forName should return a non‑null Class for a valid name", arrayListClass);
        assertEquals("Returned class should be java.util.ArrayList", java.util.ArrayList.class, arrayListClass);

        // Act & Assert: an unknown class name should result in null (per Javadoc)
        Class<?> unknownClass = ClassUtilities.forName("com.this.does.not.Exist", loader);
        assertNull("ClassUtilities.forName should return null when the class cannot be found", unknownClass);
    }
}
