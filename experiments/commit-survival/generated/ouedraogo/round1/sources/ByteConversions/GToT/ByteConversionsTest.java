package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

/**
 * Comprehensive JUnit 4 test suite for {@link ByteConversions}.
 *
 * Covers:
 *   • Normal conversion (positive byte values)
 *   • Negative byte values (sign‑extension behaviour)
 *   • Null source object
 *   • Wrong source type
 *   • Both null and non‑null {@code Converter} arguments
 *   • Private constructor visibility
 */
public class ByteConversionsTest {

    /** Normal positive byte conversion – should map directly to the same Unicode code point. */
    @Test
    public void testToCharacterBasic() {
        Byte b = 65; // ASCII 'A'
        Character c = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('A'), c);
    }

    /** Passing {@code null} as the source object must throw {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testToCharacter_NullFrom() {
        ByteConversions.toCharacter(null, null);
    }

    /** Passing an object that is not a {@code Byte} must throw {@link ClassCastException}. */
    @Test(expected = ClassCastException.class)
    public void testToCharacter_WrongType() {
        ByteConversions.toCharacter(Integer.valueOf(10), null);
    }

    /** Negative byte value –1 should become the Unicode character {@code \uFFFF}. */
    @Test
    public void testToCharacter_NegativeByteMinusOne() {
        Byte b = -1; // 0xFF
        Character c = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('\uFFFF'), c);
    }

    /** Minimum byte value (‑128) becomes {@code \uFF80} after conversion. */
    @Test
    public void testToCharacter_NegativeByteMinValue() {
        Byte b = Byte.MIN_VALUE; // -128 == 0x80
        Character c = ByteConversions.toCharacter(b, null);
        assertEquals(Character.valueOf('\uFF80'), c);
    }

    /** The {@code Converter} argument is unused; any instance (including {@code null}) must not affect the result. */
    @Test
    public void testToCharacter_WithNonNullConverter() {
        Byte b = 97; // 'a'
        Converter dummy = new Converter(new ConverterOptions());
        Character c = ByteConversions.toCharacter(b, dummy);
        assertEquals(Character.valueOf('a'), c);
    }

    /** Verify that the class has a private constructor and that it can be accessed only via reflection. */
    @Test
    public void testPrivateConstructorIsInaccessible() throws Exception {
        Constructor<ByteConversions> ctor = ByteConversions.class.getDeclaredConstructor();
        assertTrue("Constructor should be private", Modifier.isPrivate(ctor.getModifiers()));

        // Make it accessible for the purpose of this test only
        ctor.setAccessible(true);
        ByteConversions instance = ctor.newInstance();
        assertNotNull("Instance created via reflection should not be null", instance);
    }
}
