package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassConversionsTest {

    /**--------------------------------------------------------------------
     *  Public (or package‑visible) methods of ClassConversions
     *--------------------------------------------------------------------
     *  static String toString(Object from, Converter converter)
     *--------------------------------------------------------------------*/

    /**
     * Basic happy‑path test – a normal Class object should return its fully
     * qualified name.
     */
    @Test
    public void testToStringWithRegularClass() {
        String result = ClassConversions.toString(String.class, null);
        assertEquals("java.lang.String", result);
    }

    /**
     * Primitive class test – int.class is a valid Class object and its name
     * should be "int".
     */
    @Test
    public void testToStringWithPrimitiveClass() {
        String result = ClassConversions.toString(int.class, null);
        assertEquals("int", result);
    }

    /**
     * Array class test – ensure that an array Class returns the JVM‑style
     * name (e.g. "[Ljava.lang.String;").
     */
    @Test
    public void testToStringWithArrayClass() {
        String result = ClassConversions.toString(String[].class, null);
        // The name for a String[] is "[Ljava.lang.String;"
        assertEquals("[Ljava.lang.String;", result);
    }

    /**
     * The method does not use the Converter argument, but we still pass a
     * non‑null instance to verify that it is truly ignored.
     */
    @Test
    public void testToStringIgnoresConverterArgument() {
        // Build a minimal Converter – options can be default (null is also fine)
        ConverterOptions options = new ConverterOptions();
        Converter converter = new Converter(options);

        String result = ClassConversions.toString(Double.class, converter);
        assertEquals("java.lang.Double", result);
    }

    /**
     * Edge case – passing {@code null} as the {@code from} argument should
     * result in a NullPointerException because the cast yields null and the
     * subsequent call to {@code getName()} dereferences it.
     */
    @Test(expected = NullPointerException.class)
    public void testToStringNullFromThrowsNPE() {
        ClassConversions.toString(null, null);
    }

    /**
     * Edge case – passing an object that is not a {@code Class} should cause
     * a ClassCastException at the cast site.
     */
    @Test(expected = ClassCastException.class)
    public void testToStringInvalidFromThrowsClassCastException() {
        ClassConversions.toString(Integer.valueOf(42), null);
    }
}
