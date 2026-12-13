package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class VoidConversionsTest {

    /*** List of public (package‑private static) methods in VoidConversions ***/
    // static Object toNull(Object from, Converter converter)
    // static Boolean toBoolean(Object from, Converter converter)
    // static Character toCharacter(Object from, Converter converter)

    /**
     * Helper to create a minimal Converter instance.
     */
    private Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     * Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testToNullReturnsNull() {
        Converter converter = createConverter();
        Object result = VoidConversions.toNull("anyString", converter);
        assertNull("toNull should always return null", result);
    }

    @Test
    public void testToNullIgnoresInputAndConverter() {
        // Various combinations of from and converter, including nulls.
        Object[] fromValues = {null, "", "text", 123, new Object()};
        Converter[] converters = {null, createConverter()};

        for (Object from : fromValues) {
            for (Converter conv : converters) {
                assertNull("toNull must return null for any input",
                        VoidConversions.toNull(from, conv));
            }
        }
    }

    @Test
    public void testToBooleanAlwaysFalse() {
        Converter converter = createConverter();
        Boolean result = VoidConversions.toBoolean("whatever", converter);
        assertEquals("toBoolean should always return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToBooleanIgnoresAllInputs() {
        Object[] fromValues = {null, "", "true", "false", 0, 1, new Object()};
        Converter[] converters = {null, createConverter()};

        for (Object from : fromValues) {
            for (Converter conv : converters) {
                Boolean result = VoidConversions.toBoolean(from, conv);
                assertEquals("toBoolean must always be FALSE", Boolean.FALSE, result);
            }
        }
    }

    @Test
    public void testToCharacterAlwaysMinValue() {
        Converter converter = createConverter();
        Character result = VoidConversions.toCharacter(123, converter);
        assertEquals("toCharacter should always return Character.MIN_VALUE",
                Character.valueOf(Character.MIN_VALUE), result);
    }

    @Test
    public void testToCharacterIgnoresAllInputs() {
        Object[] fromValues = {null, "", "c", 0, 65535, new Object()};
        Converter[] converters = {null, createConverter()};

        for (Object from : fromValues) {
            for (Converter conv : converters) {
                Character result = VoidConversions.toCharacter(from, conv);
                assertThat("toCharacter must be the minimum char value",
                        result, is(Character.valueOf(Character.MIN_VALUE)));
            }
        }
    }

    /* -------------------------------------------------
     * Edge‑case / exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testToNullWithNullConverterDoesNotThrow() {
        // Even when the converter argument is null, the method should not NPE.
        Object result = VoidConversions.toNull("test", null);
        assertNull(result);
    }

    @Test
    public void testToBooleanWithNullConverterDoesNotThrow() {
        Boolean result = VoidConversions.toBoolean("test", null);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterWithNullConverterDoesNotThrow() {
        Character result = VoidConversions.toCharacter("test", null);
        assertEquals(Character.valueOf(Character.MIN_VALUE), result);
    }

    @Test
    public void testToBooleanWithNullFromDoesNotThrow() {
        Converter converter = createConverter();
        Boolean result = VoidConversions.toBoolean(null, converter);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterWithNullFromDoesNotThrow() {
        Converter converter = createConverter();
        Character result = VoidConversions.toCharacter(null, converter);
        assertEquals(Character.valueOf(Character.MIN_VALUE), result);
    }

    @Test
    public void testToNullWithBothParametersNullDoesNotThrow() {
        assertNull(VoidConversions.toNull(null, null));
    }
}
