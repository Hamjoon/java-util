package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_forName_5_STest {

    @Test
    public void testForName() throws Exception {
        // Use the current thread's context class loader for the test
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // 1. Normal class loading
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", loader);
        assertEquals(String.class, stringClass);

        // 2. Primitive type handling
        Class<?> intClass = ClassUtilities.forName("int", loader);
        assertEquals(int.class, intClass);

        // 3. Array type handling
        Class<?> stringArrayClass = ClassUtilities.forName("java.lang.String[]", loader);
        assertEquals(String[].class, stringArrayClass);

        // 4. Non‑existent class should result in ClassNotFoundException
        try {
            ClassUtilities.forName("com.this.does.NotExist", loader);
            fail("Expected ClassNotFoundException for a non‑existent class");
        } catch (ClassNotFoundException e) {
            // Expected path – verify the message contains the class name
            assertTrue(e.getMessage().contains("com.this.does.NotExist"));
        }
    }
}
