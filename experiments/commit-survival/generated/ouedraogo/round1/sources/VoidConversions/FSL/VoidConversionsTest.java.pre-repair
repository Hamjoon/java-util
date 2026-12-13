package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    /**
     * Helper to build a minimal {@link Converter} instance.
     * The {@code Converter} constructor requires a {@link ConverterOptions} object.
     * For the purpose of these tests the default options are sufficient.
     */
    private static Converter createConverter() {
        ConverterOptions options = new ConverterOptions(); // assumes a public no‑arg ctor
        return new Converter(options);
    }

    /* --------------------------------------------------------------------- */
    /*  toNull() tests                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToNullAlwaysReturnsNull_WithNonNullArguments() {
        Converter converter = createConverter();
        Object result = VoidConversions.toNull("any string", converter);
        assertNull("toNull should always return null even when arguments are non‑null", result);
    }

    @Test
    public void testToNullAlwaysReturnsNull_WithNullFrom() {
        Converter converter = createConverter();
        Object result = VoidConversions.toNull(null, converter);
        assertNull("toNull should return null when the source object is null", result);
    }

    @Test
    public void testToNullAlwaysReturnsNull_WithNullConverter() {
        Object result = VoidConversions.toNull("anything", null);
        assertNull("toNull should return null even when the Converter argument is null", result);
    }

    @Test
    public void testToNullAlwaysReturnsNull_WithBothArgumentsNull() {
        Object result = VoidConversions.toNull(null, null);
        assertNull("toNull should return null when both arguments are null", result);
    }

    /* --------------------------------------------------------------------- */
    /*  toBoolean() tests                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToBooleanAlwaysFalse_WithVariousInputs() {
        Converter converter = createConverter();

        // Different source objects – the method ignores the value
        Object[] sources = {
                null,
                Boolean.TRUE,
                Boolean.FALSE,
                "true",
                "false",
                0,
                1,
                new Object()
        };

        for (Object src : sources) {
            Boolean result = VoidConversions.toBoolean(src, converter);
            assertSame("toBoolean must always return Boolean.FALSE", Boolean.FALSE, result);
        }
    }

    @Test
    public void testToBooleanAlwaysFalse_WithNullConverter() {
        Boolean result = VoidConversions.toBoolean("anything", null);
        assertSame("toBoolean must return Boolean.FALSE even when Converter is null",
                Boolean.FALSE, result);
    }

    /* --------------------------------------------------------------------- */
    /*  toCharacter() tests                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToCharacterAlwaysMinValue_WithVariousInputs() {
        Converter converter = createConverter();

        // A set of diverse source objects – the conversion result is constant
        Object[] sources = {
                null,
                'a',
                "string",
                123,
                true,
                new Object()
        };

        for (Object src : sources) {
            Character result = VoidConversions.toCharacter(src, converter);
            assertEquals("toCharacter must always return Character.MIN_VALUE",
                    Character.MIN_VALUE, result.charValue());
        }
    }

    @Test
    public void testToCharacterAlwaysMinValue_WithNullConverter() {
        Character result = VoidConversions.toCharacter("anything", null);
        assertEquals("toCharacter must return Character.MIN_VALUE even when Converter is null",
                Character.MIN_VALUE, result.charValue());
    }
}
