package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassConversionsTest {

    /** Helper to create a dummy Converter – the actual conversion logic is irrelevant for ClassConversions. */
    private static Converter createDummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /** Typical use – a regular reference type. */
    @Test
    public void testToStringWithRegularClass() {
        String result = ClassConversions.toString(String.class, createDummyConverter());
        assertEquals("java.lang.String", result);
    }

    /** Primitive type class – getName() returns the primitive keyword. */
    @Test
    public void testToStringWithPrimitiveClass() {
        String result = ClassConversions.toString(int.class, createDummyConverter());
        assertEquals("int", result);
    }

    /** Array class – verify the JVM encoded name is returned. */
    @Test
    public void testToStringWithArrayClass() {
        String result = ClassConversions.toString(String[].class, createDummyConverter());
        assertEquals("[Ljava.lang.String;", result);
    }

    /** The method does not use the Converter argument; passing null should still work. */
    @Test
    public void testToStringIgnoresConverterArgument() {
        String result = ClassConversions.toString(Double.class, null);
        assertEquals("java.lang.Double", result);
    }

    /** Edge case – passing null as the ‘from’ argument should throw NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFrom() {
        ClassConversions.toString(null, createDummyConverter());
    }

    /** Edge case – passing an object that is not a Class should throw ClassCastException. */
    @Test(expected = ClassCastException.class)
    public void testToStringWithNonClassObject() {
        ClassConversions.toString(new Object(), createDummyConverter());
    }
}
