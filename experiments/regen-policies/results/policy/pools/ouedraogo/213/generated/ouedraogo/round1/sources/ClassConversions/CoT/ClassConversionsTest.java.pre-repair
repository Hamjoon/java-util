package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassConversionsTest {

    /**
     * List of public (exposed) methods in ClassConversions:
     *
     * 1. static String toString(Object from, Converter converter)
     *
     * The method expects `from` to be a {@code Class<?>} instance and returns the
     * fully‑qualified class name.  The `converter` argument is not used by the
     * implementation but is part of the method signature.
     */

    /**
     * Basic functionality test – a proper {@code Class} argument should return
     * its fully‑qualified name.
     */
    @Test
    public void testToString_WithValidClass_ReturnsClassName() {
        // Arrange
        Class<?> clazz = java.util.ArrayList.class;
        // Converter is not used, but we provide a non‑null instance to mimic normal usage.
        Converter converter = new Converter(new ConverterOptions());

        // Act
        String result = ClassConversions.toString(clazz, converter);

        // Assert
        assertEquals("java.util.ArrayList", result);
    }

    /**
     * Verify that a {@code null} `converter` does not affect the outcome.
     * The method does not touch the converter, so the result should still be
     * the class name.
     */
    @Test
    public void testToString_WithNullConverter_ReturnsClassName() {
        // Arrange
        Class<?> clazz = java.lang.String.class;
        Converter converter = null; // allowed – method ignores it

        // Act
        String result = ClassConversions.toString(clazz, converter);

        // Assert
        assertEquals("java.lang.String", result);
    }

    /**
     * Edge case – passing {@code null} as the `from` argument.
     * Expected behaviour: a {@link NullPointerException} because the code
     * attempts to call {@code getName()} on a null reference.
     */
    @Test(expected = NullPointerException.class)
    public void testToString_WithNullFrom_ThrowsNullPointerException() {
        // Arrange
        Object from = null;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        ClassConversions.toString(from, converter);

        // Exception is expected – no further assertions.
    }

    /**
     * Edge case – passing an object that is not a {@code Class<?>}.
     * Expected behaviour: a {@link ClassCastException} when the method tries
     * to cast the argument to {@code Class<?>}.
     */
    @Test(expected = ClassCastException.class)
    public void testToString_WithNonClassObject_ThrowsClassCastException() {
        // Arrange
        Object from = new java.util.Date(); // not a Class object
        Converter converter = new Converter(new ConverterOptions());

        // Act
        ClassConversions.toString(from, converter);

        // Exception is expected – no further assertions.
    }

    /**
     * Additional sanity check – using a primitive wrapper class.
     * The method should return the wrapper's fully‑qualified name.
     */
    @Test
    public void testToString_WithWrapperClass_ReturnsClassName() {
        // Arrange
        Class<?> clazz = Integer.class;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        String result = ClassConversions.toString(clazz, converter);

        // Assert
        assertEquals("java.lang.Integer", result);
    }
}
