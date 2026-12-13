package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ClassConversionsTest {

    /**
     * Typical use‑case: convert a regular reference type (String.class) to its fully‑qualified name.
     */
    @Test
    public void testToString_WithRegularClass_ReturnsQualifiedName() {
        // Arrange
        Class<?> input = String.class;
        ConverterOptions options = new ConverterOptions();          // default options are sufficient
        Converter converter = new Converter(options);              // converter is not used by the method

        // Act
        String result = ClassConversions.toString(input, converter);

        // Assert
        assertThat(result, is("java.lang.String"));
    }

    /**
     * Edge case: primitive class objects (e.g., int.class) have a name that is the primitive keyword.
     */
    @Test
    public void testToString_WithPrimitiveClass_ReturnsPrimitiveName() {
        // Arrange
        Class<?> input = int.class;
        Converter converter = new Converter(new ConverterOptions());

        // Act
        String result = ClassConversions.toString(input, converter);

        // Assert
        assertThat(result, is("int"));
    }

    /**
     * Error scenario: the method expects the {@code from} argument to be a {@code Class<?>}.
     * Supplying any other object should result in a {@link ClassCastException}.
     */
    @Test(expected = ClassCastException.class)
    public void testToString_WithInvalidObject_ThrowsClassCastException() {
        // Arrange
        Object notAClass = new Object();               // not a Class instance
        Converter converter = new Converter(new ConverterOptions());

        // Act – this should throw ClassCastException
        ClassConversions.toString(notAClass, converter);
    }

    /**
     * Verify that the {@code converter} argument is truly ignored.
     * Passing {@code null} should not affect the outcome.
     */
    @Test
    public void testToString_WithNullConverter_IgnoresConverter() {
        // Arrange
        Class<?> input = Boolean.class;
        Converter nullConverter = null;   // explicit null

        // Act
        String result = ClassConversions.toString(input, nullConverter);

        // Assert
        assertThat(result, is("java.lang.Boolean"));
    }
}
