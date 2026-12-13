package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

public class ClassUtilities_forName_5_SDTest {

    @Test
    public void testForName() {
        // Positive case: a known class should be resolved correctly.
        String existingClassName = "java.util.ArrayList";
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        Class<?> result = ClassUtilities.forName(existingClassName, loader);
        assertNotNull("ClassUtilities.forName should return a non‑null Class for a valid name", result);
        assertEquals("Returned Class should be java.util.ArrayList", ArrayList.class, result);

        // Negative case: a non‑existent class should result in null rather than throwing.
        String missingClassName = "com.cedarsoftware.util.DoesNotExist";
        Class<?> missingResult = ClassUtilities.forName(missingClassName, loader);
        assertNull("ClassUtilities.forName should return null for an unknown class name", missingResult);
    }
}
