package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ClassConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassConversionsTest {

    /**
     * Typical use – a regular reference type should be converted to its fully‑qualified name.
     */
    @Test
    public void testToString_WithRegularClass_ReturnsClassName() {
        // Arrange
        Object from = String.class;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        String result = ClassConversions.toString(from, converter);

        // Assert
        assertEquals("java.lang.String", result);
    }

    /**
     * Edge case – primitive class objects (e.g., int.class) also have a name.
     */
    @Test
    public void testToString_WithPrimitiveClass_ReturnsPrimitiveName() {
        // Arrange
        Object from = int.class;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        String result = ClassConversions.toString(from, converter);

        // Assert
        assertEquals("int", result);
    }

    /**
     * Edge case – the {@code Converter} argument is unused; passing {@code null}
     * must not affect the result.
     */
    @Test
    public void testToString_WithNullConverter_IgnoresConverter() {
        // Arrange
        Object from = java.util.Date.class;
        Converter converter = null; // deliberately null

        // Act
        String result = ClassConversions.toString(from, converter);

        // Assert
        assertEquals("java.util.Date", result);
    }

    /**
     * Error scenario – {@code from} is {@code null}. The method attempts to
     * invoke {@code getName()} on a {@code null} reference, which should raise
     * a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_WithNullFrom_ThrowsNullPointerException() {
        // Arrange
        Object from = null;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        ClassConversions.toString(from, converter);
        // Exception is expected, no further assertions.
    }

    /**
     * Error scenario – {@code from} is not a {@code Class} instance. The cast
     * to {@code Class<?>} must fail, producing a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToString_WithInvalidFrom_ThrowsClassCastException() {
        // Arrange
        Object from = new Object(); // not a Class
        Converter converter = new Converter(new ConverterOptions());

        // Act
        ClassConversions.toString(from, converter);
        // Exception is expected, no further assertions.
    }
}
