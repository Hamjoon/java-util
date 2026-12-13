package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    // Helper method to obtain a real Converter instance.
    private static Converter createRealConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToNullReturnsNull_WithNonNullArguments() {
        Object from = new Object();
        Converter converter = createRealConverter();

        Object result = VoidConversions.toNull(from, converter);
        assertNull("toNull should always return null regardless of arguments", result);
    }

    @Test
    public void testToNullReturnsNull_WithNullFrom() {
        Converter converter = createRealConverter();

        Object result = VoidConversions.toNull(null, converter);
        assertNull("toNull should return null even when the 'from' argument is null", result);
    }

    @Test
    public void testToNullReturnsNull_WithNullConverter() {
        Object from = "any string";

        Object result = VoidConversions.toNull(from, null);
        assertNull("toNull should return null even when the Converter argument is null", result);
    }

    @Test
    public void testToBooleanAlwaysFalse_WithVariousInputs() {
        Converter converter = createRealConverter();

        assertEquals("toBoolean must always return Boolean.FALSE for a non‑null object",
                Boolean.FALSE, VoidConversions.toBoolean(new Object(), converter));

        assertEquals("toBoolean must always return Boolean.FALSE for a String",
                Boolean.FALSE, VoidConversions.toBoolean("true", converter));

        assertEquals("toBoolean must always return Boolean.FALSE for an Integer",
                Boolean.FALSE, VoidConversions.toBoolean(123, converter));

        assertEquals("toBoolean must always return Boolean.FALSE for null input",
                Boolean.FALSE, VoidConversions.toBoolean(null, converter));
    }

    @Test
    public void testToBooleanIgnoresConverter() {
        // Pass a null converter – method should still return FALSE.
        assertEquals(Boolean.FALSE, VoidConversions.toBoolean("anything", null));
    }

    @Test
    public void testToCharacterAlwaysMinValue_WithVariousInputs() {
        Converter converter = createRealConverter();

        assertEquals("toCharacter must always return Character.MIN_VALUE for a non‑null object",
                Character.MIN_VALUE, VoidConversions.toCharacter(new Object(), converter).charValue());

        assertEquals("toCharacter must always return Character.MIN_VALUE for a String",
                Character.MIN_VALUE, VoidConversions.toCharacter("abc", converter).charValue());

        assertEquals("toCharacter must always return Character.MIN_VALUE for an Integer",
                Character.MIN_VALUE, VoidConversions.toCharacter(42, converter).charValue());

        assertEquals("toCharacter must always return Character.MIN_VALUE for null input",
                Character.MIN_VALUE, VoidConversions.toCharacter(null, converter).charValue());
    }

    @Test
    public void testToCharacterIgnoresConverter() {
        // Pass a null converter – method should still return MIN_VALUE.
        assertEquals(Character.MIN_VALUE, VoidConversions.toCharacter("xyz", null).charValue());
    }
}
