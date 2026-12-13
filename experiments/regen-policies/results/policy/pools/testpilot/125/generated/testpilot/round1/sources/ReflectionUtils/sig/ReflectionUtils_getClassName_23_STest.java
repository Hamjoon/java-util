package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_23_STest {

    /** Simple class used to verify that the fully‑qualified name of a user‑defined type is returned. */
    static class MyClass {}

    @Test
    public void testGetClassName() {
        // ordinary object
        assertEquals("java.lang.String", ReflectionUtils.getClassName("hello"));

        // wrapper type
        assertEquals("java.lang.Integer", ReflectionUtils.getClassName(Integer.valueOf(42)));

        // array type – the JVM's internal name is expected
        assertEquals("[I", ReflectionUtils.getClassName(new int[]{1, 2, 3}));

        // null handling – the utility should return the literal "null"
        assertEquals("null", ReflectionUtils.getClassName(null));

        // user‑defined class – fully qualified name should be returned
        assertEquals(
                "com.cedarsoftware.util.ReflectionUtils_getClassName_23_STest$MyClass",
                ReflectionUtils.getClassName(new MyClass()));
    }
}
