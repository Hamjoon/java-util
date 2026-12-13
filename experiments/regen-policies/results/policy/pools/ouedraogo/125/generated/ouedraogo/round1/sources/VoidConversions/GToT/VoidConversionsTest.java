package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class VoidConversionsTest {

    /**
     * Helper to create a minimal {@link Converter} instance.
     * The {@code Converter} constructor requires a {@link ConverterOptions} object.
     * For the purpose of these tests the actual options are irrelevant because
     * {@code VoidConversions} never consults the converter.
     */
    private Converter createConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor (the library provides it).
        // If the real library requires configuration, the default instance is still sufficient
        // because the methods under test ignore the converter.
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  Tests for toNull(...)
     * ------------------------------------------------- */

    @Test
    public void testToNullReturnsNull_WithNonNullFromAndConverter() {
        Object from = new Object();
        Converter converter = createConverter();

        Object result = VoidConversions.toNull(from, converter);
        assertNull("toNull should always return null", result);
    }

    @Test
    public void testToNullReturnsNull_WithNullFromAndConverter() {
        Object from = null;
        Converter converter = createConverter();

        Object result = VoidConversions.toNull(from, converter);
        assertNull("toNull should return null even when the source object is null", result);
    }

    @Test
    public void testToNullReturnsNull_WithNullConverter() {
        Object from = "any value";

        Object result = VoidConversions.toNull(from, null);
        assertNull("toNull should return null even when the converter argument is null", result);
    }

    /* -------------------------------------------------
     *  Tests for toBoolean(...)
     * ------------------------------------------------- */

    @Test
    public void testToBooleanAlwaysFalse_WithVariousInputs() {
        Converter converter = createConverter();

        // Different kinds of 'from' values – they should all yield Boolean.FALSE
        Object[] testValues = {
                null,
                "",
                "true",
                Boolean.TRUE,
                1,
                new Object()
        };

        for (Object from : testValues) {
            Boolean result = VoidConversions.toBoolean(from, converter);
            assertEquals("toBoolean must always return Boolean.FALSE", Boolean.FALSE, result);
        }
    }

    @Test
    public void testToBooleanWithNullConverter() {
        Boolean result = VoidConversions.toBoolean("ignored", null);
        assertEquals("toBoolean must return Boolean.FALSE even when converter is null",
                Boolean.FALSE, result);
    }

    /* -------------------------------------------------
     *  Tests for toCharacter(...)
     * ------------------------------------------------- */

    @Test
    public void testToCharacterAlwaysMinValue_WithVariousInputs() {
        Converter converter = createConverter();

        // Same idea as the Boolean test – the source value is irrelevant.
        Object[] testValues = {
                null,
                "",
                "c",
                'x',
                123,
                new Object()
        };

        for (Object from : testValues) {
            Character result = VoidConversions.toCharacter(from, converter);
            assertEquals("toCharacter must always return Character.MIN_VALUE",
                    Character.valueOf(Character.MIN_VALUE), result);
        }
    }

    @Test
    public void testToCharacterWithNullConverter() {
        Character result = VoidConversions.toCharacter("whatever", null);
        assertEquals("toCharacter must return Character.MIN_VALUE even when converter is null",
                Character.valueOf(Character.MIN_VALUE), result);
    }

    /* -------------------------------------------------
     *  Reflection based sanity checks (optional but useful)
     * ------------------------------------------------- */

    @Test
    public void testMethodSignaturesExist() throws NoSuchMethodException {
        // Verify that the three static methods are present with the exact signatures expected.
        assertNotNull(VoidConversions.class.getDeclaredMethod("toNull", Object.class, Converter.class));
        assertNotNull(VoidConversions.class.getDeclaredMethod("toBoolean", Object.class, Converter.class));
        assertNotNull(VoidConversions.class.getDeclaredMethod("toCharacter", Object.class, Converter.class));
    }

    @Test
    public void testMethodsDoNotThrowUnexpectedExceptions() {
        // Ensure that invoking the methods with null arguments never throws an exception.
        try {
            VoidConversions.toNull(null, null);
            VoidConversions.toBoolean(null, null);
            VoidConversions.toCharacter(null, null);
        } catch (Exception e) {
            fail("VoidConversions methods should not throw any exception, but got: " + e);
        }
    }
}
