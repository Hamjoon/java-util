package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link VoidConversions}.
 *
 * The methods in {@code VoidConversions} deliberately ignore their inputs
 * and return constant values:
 * <ul>
 *   <li>{@code toNull}    – always returns {@code null}</li>
 *   <li>{@code toBoolean} – always returns {@code Boolean.FALSE}</li>
 *   <li>{@code toCharacter} – always returns {@code Character.MIN_VALUE}</li>
 * </ul>
 *
 * The tests verify that these contracts hold for a variety of
 * {@code from} arguments (including {@code null}) and for both a
 * real {@link Converter} instance and a {@code null} converter.
 */
public class VoidConversionsTest {

    /** Helper to create a minimal {@link Converter} instance. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // Passing a fresh instance is sufficient for these tests because
        // the conversion methods under test never invoke any Converter APIs.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToNullReturnsNull_WithVariousInputs() {
        Converter converter = createConverter();

        // Input: null
        assertNull("toNull(null, converter) should return null",
                VoidConversions.toNull(null, converter));

        // Input: a String
        assertNull("toNull(\"test\", converter) should return null",
                VoidConversions.toNull("test", converter));

        // Input: an Integer
        assertNull("toNull(123, converter) should return null",
                VoidConversions.toNull(123, converter));

        // Input: a custom object
        Object dummy = new Object();
        assertNull("toNull(dummyObject, converter) should return null",
                VoidConversions.toNull(dummy, converter));

        // Input: null converter (method should ignore the converter argument)
        assertNull("toNull(\"any\", null) should still return null",
                VoidConversions.toNull("any", null));
    }

    @Test
    public void testToBooleanAlwaysReturnsFalse() {
        Converter converter = createConverter();

        // The method always returns Boolean.FALSE – we verify identity as well as value.
        Boolean result1 = VoidConversions.toBoolean(null, converter);
        assertSame("toBoolean(null, converter) should return Boolean.FALSE (same instance)",
                Boolean.FALSE, result1);
        assertFalse("toBoolean(null, converter) should be false", result1);

        Boolean result2 = VoidConversions.toBoolean("true", converter);
        assertSame("toBoolean(\"true\", converter) should return Boolean.FALSE (same instance)",
                Boolean.FALSE, result2);
        assertFalse("toBoolean(\"true\", converter) should be false", result2);

        Boolean result3 = VoidConversions.toBoolean(1, converter);
        assertSame("toBoolean(1, converter) should return Boolean.FALSE (same instance)",
                Boolean.FALSE, result3);
        assertFalse("toBoolean(1, converter) should be false", result3);

        // Null converter – still should return the constant.
        Boolean result4 = VoidConversions.toBoolean("any", null);
        assertSame("toBoolean(\"any\", null) should return Boolean.FALSE (same instance)",
                Boolean.FALSE, result4);
        assertFalse("toBoolean(\"any\", null) should be false", result4);
    }

    @Test
    public void testToCharacterAlwaysReturnsMinValue() {
        Converter converter = createConverter();

        char expected = Character.MIN_VALUE;

        // Various inputs – all must yield the same character.
        assertEquals("toCharacter(null, converter) should return Character.MIN_VALUE",
                expected, VoidConversions.toCharacter(null, converter).charValue());

        assertEquals("toCharacter(\"abc\", converter) should return Character.MIN_VALUE",
                expected, VoidConversions.toCharacter("abc", converter).charValue());

        assertEquals("toCharacter(123, converter) should return Character.MIN_VALUE",
                expected, VoidConversions.toCharacter(123, converter).charValue());

        Object dummy = new Object();
        assertEquals("toCharacter(dummyObject, converter) should return Character.MIN_VALUE",
                expected, VoidConversions.toCharacter(dummy, converter).charValue());

        // Null converter – method still returns the constant.
        assertEquals("toCharacter(\"any\", null) should return Character.MIN_VALUE",
                expected, VoidConversions.toCharacter("any", null).charValue());
    }

    @Test
    public void testVoidConversionsClassIsNotInstantiable() throws Exception {
        // The class has a private constructor; trying to instantiate via reflection should fail
        // unless we explicitly make it accessible. The test ensures the constructor is indeed private.
        java.lang.reflect.Constructor<VoidConversions> ctor = VoidConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", java.lang.reflect.Modifier.isPrivate(ctor.getModifiers()));

        // Attempting to invoke it without setting accessible should throw IllegalAccessException.
        try {
            ctor.newInstance();
            fail("Expected IllegalAccessException when invoking private constructor without setAccessible(true)");
        } catch (IllegalAccessException expected) {
            // Expected path
        }

        // If we force accessibility, we *can* instantiate, but the resulting object is meaningless.
        // This part is just to demonstrate that the constructor exists and is private.
        ctor.setAccessible(true);
        VoidConversions instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }
}
