package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ClassUtilities#forName(String, ClassLoader)}.
 */
public class ClassUtilities_forName_6_STest {

    @Test
    public void testForName() throws Exception {
        // Arrange – obtain a class loader that can load standard JDK classes
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // Act & Assert – a known class can be loaded
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", loader);
        assertSame("Should resolve to java.lang.String", String.class, stringClass);

        // Act & Assert – an array class can be loaded using the internal JVM descriptor
        Class<?> stringArrayClass = ClassUtilities.forName("[Ljava.lang.String;", loader);
        assertTrue("Result should be an array type", stringArrayClass.isArray());
        assertSame("Component type should be java.lang.String", String.class, stringArrayClass.getComponentType());

        // Act & Assert – a non‑existent class results in a ClassNotFoundException
        try {
            ClassUtilities.forName("com.cedarsoftware.fake.DoesNotExist", loader);
            fail("Expected ClassNotFoundException for an unknown class name");
        } catch (ClassNotFoundException e) {
            // Verify that the exception message contains the requested class name
            assertThat(e.getMessage(), Matchers.containsString("com.cedarsoftware.fake.DoesNotExist"));
        }
    }
}
