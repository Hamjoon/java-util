package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ClassConversions}.
 *
 * The class under test only provides a single static method {@code toString(Object, Converter)}.
 * The method:
 *   1. Casts the {@code from} argument to {@code Class<?>}.
 *   2. Returns {@code Class#getName()}.
 *
 * The tests below verify the normal behaviour, handling of primitive and array types,
 * and the expected failures when the contract is violated (null or non‑Class argument).
 */
public class ClassConversionsTest {

    /** Helper to create a default {@link Converter} instance. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor according to the provided API.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void toString_ReturnsFullyQualifiedName_ForRegularClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String.class, converter);
        assertEquals("java.lang.String", result);
    }

    @Test
    public void toString_ReturnsPrimitiveName_ForPrimitiveClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(int.class, converter);
        // Primitive class name is the keyword itself.
        assertEquals("int", result);
    }

    @Test
    public void toString_ReturnsArrayDescriptor_ForArrayClass() {
        Converter converter = createConverter();
        String result = ClassConversions.toString(String[].class, converter);
        // The internal name for a one‑dimensional object array is "[L<classname>;".
        assertEquals("[Ljava.lang.String;", result);
    }

    @Test
    public void toString_IsIndependentOfConverterArgument() {
        // Pass a fully configured converter – it should not affect the result.
        Converter converter = createConverter();
        // The method does not use the converter, so any non‑null instance works.
        String result = ClassConversions.toString(Long.class, converter);
        assertEquals("java.lang.Long", result);
    }

    @Test(expected = ClassCastException.class)
    public void toString_ThrowsClassCastException_WhenFromIsNotClass() {
        Converter converter = createConverter();
        // Pass an object that is not a Class – the internal cast should fail.
        ClassConversions.toString("not a class", converter);
    }

    @Test(expected = NullPointerException.class)
    public void toString_ThrowsNullPointerException_WhenFromIsNull() {
        Converter converter = createConverter();
        // Casting null to Class<?> succeeds, but invoking getName() on the null reference throws NPE.
        ClassConversions.toString(null, converter);
    }

    @Test
    public void toString_ReturnsSameResult_ForRepeatedCalls() {
        Converter converter = createConverter();
        String first = ClassConversions.toString(java.util.Date.class, converter);
        String second = ClassConversions.toString(java.util.Date.class, converter);
        assertEquals(first, second);
        assertEquals("java.util.Date", first);
    }

    @Test
    public void toString_DoesNotModifyInputObject() {
        Converter converter = createConverter();
        Class<?> input = java.math.BigDecimal.class;
        String before = input.getName();
        String result = ClassConversions.toString(input, converter);
        // Ensure the original Class object is unchanged.
        assertEquals(before, input.getName());
        assertEquals("java.math.BigDecimal", result);
    }
}
