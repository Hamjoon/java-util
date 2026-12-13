package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    /**
     * Helper method to create a simple {@link Converter} instance.
     * The {@link Converter} constructor requires a {@link ConverterOptions} object.
     */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToNullAlwaysReturnsNull_WithNullFrom() {
        Converter converter = createConverter();
        Object result = VoidConversions.toNull(null, converter);
        assertNull("toNull should return null when 'from' is null", result);
    }

    @Test
    public void testToNullAlwaysReturnsNull_WithVariousFromValues() {
        Converter converter = createConverter();

        // String input
        assertNull("toNull should return null for a String input",
                VoidConversions.toNull("some string", converter));

        // Integer input
        assertNull("toNull should return null for an Integer input",
                VoidConversions.toNull(123, converter));

        // Custom object
        Object custom = new Object();
        assertNull("toNull should return null for an arbitrary object",
                VoidConversions.toNull(custom, converter));

        // Null converter (allowed by signature)
        assertNull("toNull should return null when converter is null",
                VoidConversions.toNull("test", null));
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse_WithNullFrom() {
        Converter converter = createConverter();
        Boolean result = VoidConversions.toBoolean(null, converter);
        assertEquals("toBoolean should always return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse_WithVariousFromValues() {
        Converter converter = createConverter();

        // True-like string – should still be FALSE
        assertEquals(Boolean.FALSE,
                VoidConversions.toBoolean("true", converter));

        // False-like string
        assertEquals(Boolean.FALSE,
                VoidConversions.toBoolean("false", converter));

        // Numeric value
        assertEquals(Boolean.FALSE,
                VoidConversions.toBoolean(1, converter));

        // Custom object
        assertEquals(Boolean.FALSE,
                VoidConversions.toBoolean(new Object(), converter));

        // Null converter
        assertEquals(Boolean.FALSE,
                VoidConversions.toBoolean("anything", null));
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue_WithNullFrom() {
        Converter converter = createConverter();
        Character result = VoidConversions.toCharacter(null, converter);
        assertEquals("toCharacter should always return Character.MIN_VALUE",
                Character.MIN_VALUE, result.charValue());
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue_WithVariousFromValues() {
        Converter converter = createConverter();

        // Normal character
        assertEquals(Character.MIN_VALUE,
                VoidConversions.toCharacter('A', converter).charValue());

        // String
        assertEquals(Character.MIN_VALUE,
                VoidConversions.toCharacter("string", converter).charValue());

        // Number
        assertEquals(Character.MIN_VALUE,
                VoidConversions.toCharacter(42, converter).charValue());

        // Custom object
        assertEquals(Character.MIN_VALUE,
                VoidConversions.toCharacter(new Object(), converter).charValue());

        // Null converter
        assertEquals(Character.MIN_VALUE,
                VoidConversions.toCharacter("anything", null).charValue());
    }

    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        // Verify that the private constructor cannot be invoked without reflection.
        try {
            VoidConversions.class.getDeclaredConstructor().newInstance();
            fail("Expected IllegalAccessException when invoking private constructor without setAccessible(true)");
        } catch (IllegalAccessException expected) {
            // Expected path
        }

        // Using reflection to make it accessible should succeed, proving the constructor exists.
        java.lang.reflect.Constructor<VoidConversions> ctor =
                VoidConversions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        VoidConversions instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }
}
