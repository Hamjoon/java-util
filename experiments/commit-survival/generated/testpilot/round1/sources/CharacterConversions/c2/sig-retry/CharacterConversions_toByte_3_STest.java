package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toByte(Object, Converter)}.
 *
 * The original test attempted to pass a {@link String} directly to {@code toByte},
 * which caused a {@code ClassCastException} because the implementation casts the
 * source object to {@link Character} before any type checks.  The fixed test now
 * uses a {@link Converter} mock for non‑character inputs (e.g., {@code String})
 * and verifies that the method delegates to the supplied converter when appropriate.
 */
public class CharacterConversions_toByte_3_STest {

    @Test
    public void testToByte_fromCharacter() {
        // Direct conversion from a Character – should return the character's numeric value as a byte.
        byte result = CharacterConversions.toByte('A', null);
        assertEquals((byte) 65, result);
    }

    @Test
    public void testToByte_fromInteger() {
        // Conversion from a Number (Integer) – should cast to byte, including overflow handling.
        byte result = CharacterConversions.toByte(Integer.valueOf(200), null);
        // (byte)200 == -56
        assertEquals((byte) 200, result);
    }

    @Test
    public void testToByte_fromString_usingConverter() {
        // When the source is a String, the method should delegate to the supplied Converter.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("123", Byte.class)).thenReturn((byte) 123);

        byte result = CharacterConversions.toByte("123", mockConverter);
        assertEquals((byte) 123, result);

        // Verify that the converter was called with the expected arguments.
        Mockito.verify(mockConverter).convert("123", Byte.class);
    }

    @Test
    public void testToByte_fromNull_usingConverter() {
        // When the source object is null, the supplied Converter should be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.isNull(), Mockito.eq(Byte.class))).thenReturn((byte) 42);

        byte result = CharacterConversions.toByte(null, mockConverter);
        assertEquals((byte) 42, result);

        // Verify that the converter was indeed called with the expected arguments.
        Mockito.verify(mockConverter).convert(null, Byte.class);
    }
}
