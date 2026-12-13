package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ByteConversions#toCharacter(Object, Converter)}.
 *
 * The original test attempted to pass a {@link Character} directly to the method,
 * which caused a {@code ClassCastException} because {@code ByteConversions} is
 * intended to convert *from* a {@code Byte} (or compatible types) to a
 * {@code Character}.  The test has been updated to reflect the correct contract:
 * <ul>
 *   <li>Valid {@code Byte}, {@code Number}, and single‑character {@code String}
 *       inputs are converted to the corresponding {@code Character}.</li>
 *   <li>A {@code null} source returns {@code null}.</li>
 *   <li>A {@code String} longer than one character results in an
 *       {@code IllegalArgumentException}.</li>
 *   <li>Unsupported source types are delegated to the supplied {@link Converter}.</li>
 * </ul>
 */
public class ByteConversions_toCharacter_1_STest {

    @Test
    public void testToCharacter_ValidConversions() {
        // Byte value 65 corresponds to 'A'
        assertEquals(Character.valueOf('A'), ByteConversions.toCharacter(Byte.valueOf((byte) 65), null));

        // Short value 66 corresponds to 'B' (Number handling)
        assertEquals(Character.valueOf('B'), ByteConversions.toCharacter(Short.valueOf((short) 66), null));

        // Single‑character String – should be converted to that character
        assertEquals(Character.valueOf('C'), ByteConversions.toCharacter("C", null));
    }

    @Test
    public void testToCharacter_NullSource() {
        // Null source – should return null
        assertNull(ByteConversions.toCharacter(null, null));
    }

    @Test
    public void testToCharacter_StringTooLong() {
        // String longer than one character – should throw IllegalArgumentException
        try {
            ByteConversions.toCharacter("TooLong", null);
            fail("Expected IllegalArgumentException for a String longer than one character");
        } catch (IllegalArgumentException ignored) {
            // expected path
        }
    }

    @Test
    public void testToCharacter_DelegatesToConverter() {
        // An unsupported source type (e.g., Character) should be delegated to the provided Converter
        Character source = Character.valueOf('X');
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, Character.class)).thenReturn('Z');

        assertEquals(Character.valueOf('Z'), ByteConversions.toCharacter(source, mockConverter));
        Mockito.verify(mockConverter).convert(source, Character.class);
    }
}
