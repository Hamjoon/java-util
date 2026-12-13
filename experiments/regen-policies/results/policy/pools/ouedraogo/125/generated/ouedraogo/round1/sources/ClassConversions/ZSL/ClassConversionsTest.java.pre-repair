package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassConversionsTest {

    /**
     * Helper method to create a minimal {@link Converter} instance.
     * The {@code Converter} constructor requires a {@link ConverterOptions} object.
     * We use a fresh instance with the default configuration.
     */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringWithRegularClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String.class, converter);
        assertEquals("java.lang.String", result);
    }

    @Test
    public void testToStringWithPrimitiveClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(int.class, converter);
        // Primitive class names are the Java keyword, not the wrapper name.
        assertEquals("int", result);
    }

    @Test
    public void testToStringWithArrayClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String[].class, converter);
        // The JVM name for a one‑dimensional object array is "[L<classname>;"
        assertEquals("[Ljava.lang.String;", result);
    }

    @Test
    public void testToStringIgnoresConverterParameter() {
        // Create two distinct Converter instances – they should have no impact on the result.
        Converter converterA = createConverter();
        Converter converterB = createConverter();

        String resultA = ClassConversions.toString(Double.class, converterA);
        String resultB = ClassConversions.toString(Double.class, converterB);

        assertEquals("java.lang.Double", resultA);
        assertEquals("java.lang.Double", resultB);
        // Ensure the two results are identical, proving the converter is not used.
        assertEquals(resultA, resultB);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFromThrowsNPE() {
        Converter converter = createConverter();
        // Passing null for the 'from' argument leads to a NullPointerException
        // when the method attempts to invoke getName() on the null reference.
        ClassConversions.toString(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWithNonClassObjectThrowsClassCastException() {
        Converter converter = createConverter();
        // An object that is not a java.lang.Class should cause a ClassCastException.
        ClassConversions.toString(new Object(), converter);
    }
}
