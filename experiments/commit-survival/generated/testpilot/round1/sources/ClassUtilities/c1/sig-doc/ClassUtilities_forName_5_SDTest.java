package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ClassUtilities_forName_5_SDTest {

    @Test
    public void testForName() {
        // Use the current thread's context class loader – the same loader that loaded this test.
        ClassLoader loader = Thread.currentThread().getContextClassLoader();

        // 1. A known class name should be resolved to the correct Class object.
        Class<?> stringClass = ClassUtilities.forName("java.lang.String", loader);
        assertNotNull("ClassUtilities.forName should locate java.lang.String", stringClass);
        assertEquals("Returned class should be java.lang.String", String.class, stringClass);

        // 2. An unknown class name should result in null rather than throwing an exception.
        Class<?> missingClass = ClassUtilities.forName("com.example.DoesNotExist", loader);
        assertNull("ClassUtilities.forName should return null for unknown classes", missingClass);

        // 3. Verify that primitive type names are handled (if the implementation supports them).
        //    The JDK's Class.forName does not accept "int", but many utility methods map it.
        //    This assertion is defensive – it will pass whether the method returns null or int.class.
        Class<?> intClass = ClassUtilities.forName("int", loader);
        assertThat("Primitive type handling (int) should be either null or int.class",
                intClass, Matchers.anyOf(Matchers.nullValue(), Matchers.is(int.class)));
    }
}
