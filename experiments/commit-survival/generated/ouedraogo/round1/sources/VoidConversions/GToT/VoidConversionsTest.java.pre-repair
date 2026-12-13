package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class VoidConversionsTest {

    // -----------------------------------------------------------------
    // 1. List of public (package‑visible) static methods in VoidConversions
    // -----------------------------------------------------------------
    // static Object   toNull(Object from, Converter converter)
    // static Boolean  toBoolean(Object from, Converter converter)
    // static Character toCharacter(Object from, Converter converter)

    // -----------------------------------------------------------------
    // 2. Basic functionality tests (typical use cases)
    // -----------------------------------------------------------------

    @Test
    public void testToNullReturnsNull() {
        // typical case – non‑null arguments
        Object result = VoidConversions.toNull(new Object(), new Converter(new ConverterOptions()));
        assertNull("toNull should always return null", result);

        // typical case – null arguments (edge case)
        result = VoidConversions.toNull(null, null);
        assertNull("toNull should return null even when both arguments are null", result);
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse() {
        // typical case – non‑null arguments
        Boolean result = VoidConversions.toBoolean("anyString", new Converter(new ConverterOptions()));
        assertNotNull("toBoolean must never return null", result);
        assertEquals("toBoolean should always return Boolean.FALSE", Boolean.FALSE, result);

        // edge case – null arguments
        result = VoidConversions.toBoolean(null, null);
        assertNotNull("toBoolean must never return null even with null arguments", result);
        assertEquals("toBoolean should still return Boolean.FALSE", Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue() {
        // typical case – non‑null arguments
        Character result = VoidConversions.toCharacter(123, new Converter(new ConverterOptions()));
        assertNotNull("toCharacter must never return null", result);
        assertEquals("toCharacter should always return Character.MIN_VALUE",
                Character.valueOf(Character.MIN_VALUE), result);

        // edge case – null arguments
        result = VoidConversions.toCharacter(null, null);
        assertNotNull("toCharacter must never return null even with null arguments", result);
        assertEquals("toCharacter should still return Character.MIN_VALUE",
                Character.valueOf(Character.MIN_VALUE), result);
    }

    // -----------------------------------------------------------------
    // 3. Additional edge‑case / exception handling tests
    // -----------------------------------------------------------------
    // The three conversion methods ignore their inputs and never throw.
    // Nevertheless we verify that passing unusual objects (including a
    // Converter that throws when used) does not affect the outcome.

    @Test
    public void testToNullIgnoresThrowingConverter() {
        Converter throwingConverter = new Converter(new ConverterOptions()) {
            @Override
            public <T> T convert(Object from, Class<T> toType) {
                throw new RuntimeException("Converter should never be called");
            }
        };
        // The method must not invoke the converter, therefore no exception.
        Object result = VoidConversions.toNull("any", throwingConverter);
        assertNull(result);
    }

    @Test
    public void testToBooleanIgnoresThrowingConverter() {
        Converter throwingConverter = new Converter(new ConverterOptions()) {
            @Override
            public <T> T convert(Object from, Class<T> toType) {
                throw new RuntimeException("Converter should never be called");
            }
        };
        Boolean result = VoidConversions.toBoolean("any", throwingConverter);
        assertEquals(Boolean.FALSE, result);
    }

    @Test
    public void testToCharacterIgnoresThrowingConverter() {
        Converter throwingConverter = new Converter(new ConverterOptions()) {
            @Override
            public <T> T convert(Object from, Class<T> toType) {
                throw new RuntimeException("Converter should never be called");
            }
        };
        Character result = VoidConversions.toCharacter("any", throwingConverter);
        assertEquals(Character.valueOf(Character.MIN_VALUE), result);
    }
}
