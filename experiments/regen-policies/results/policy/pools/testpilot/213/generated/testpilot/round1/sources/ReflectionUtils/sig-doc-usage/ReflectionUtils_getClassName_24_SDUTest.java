package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_getClassName_24_SDUTest {

    /** Simple inner class used to verify handling of nested types. */
    static class SampleInner {}

    @Test
    public void testGetClassName() {
        // regular object
        String str = "hello";
        assertEquals("java.lang.String", ReflectionUtils.getClassName(str));

        // wrapper type
        Integer num = 42;
        assertEquals("java.lang.Integer", ReflectionUtils.getClassName(num));

        // inner class instance – the JVM uses $ in the binary name
        SampleInner inner = new SampleInner();
        assertEquals("com.cedarsoftware.util.ReflectionUtils_getClassName_24_SDUTest$SampleInner",
                     ReflectionUtils.getClassName(inner));

        // null handling – should return the literal string "null"
        assertEquals("null", ReflectionUtils.getClassName(null));
    }
}
