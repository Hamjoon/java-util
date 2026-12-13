package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_forName_6_SDTest {

    @Test
    public void testForName() {
        // Use the current class's class loader for the lookup
        ClassLoader loader = this.getClass().getClassLoader();

        // 1. A known class name should resolve to the correct Class object
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", loader);
        assertEquals("java.lang.String should resolve to String.class", String.class, stringClass);

        // 2. A primitive type name should resolve to the corresponding primitive Class
        Class<?> intClass = ClassUtilities.forName("int", loader);
        assertEquals("int should resolve to int.class", int.class, intClass);

        // 3. An array type name should resolve to the correct array Class
        Class<?> stringArrayClass = ClassUtilities.forName("java.lang.String[]", loader);
        assertTrue("java.lang.String[] should resolve to a String array class",
                stringArrayClass.isArray() && stringArrayClass.getComponentType() == String.class);

        // 4. A non‑existent class name should return null rather than throwing an exception
        Class<?> missingClass = ClassUtilities.forName("com.cedarsoftware.util.DoesNotExist", loader);
        assertNull("Non‑existent class should return null", missingClass);
    }
}
