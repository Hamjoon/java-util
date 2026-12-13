package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
 *
 * The original test attempted to pass a primitive {@code char[]} which caused a
 * {@code ClassCastException} because {@code CharacterArrayConversions.toStringBuffer}
 * expects an {@code Object} that is either a {@code Character[]} or {@code null}.
 * This fixed version only supplies supported source types.
 */
public class CharacterArrayConversions_toStringBuffer_3_STest {

    @Test
    public void testToStringBuffer_withObjectCharacterArray() {
        // Arrange – a mock Converter (the method under test does not use it for the
        // supported source types, but the signature requires it).
        Converter mockConverter = Mockito.mock(Converter.class);

        // Convert an object Character[] to a StringBuffer.
        Character[] objectChars = new Character[]{'J', 'U', 'N', 'I', 'T'};
        StringBuffer sbFromObject = CharacterArrayConversions.toStringBuffer(objectChars, mockConverter);
        assertNotNull("Result should not be null for a non‑null Character[]", sbFromObject);
        assertEquals("JUNIT", sbFromObject.toString());
    }

    @Test
    public void testToStringBuffer_withNullSource() {
        // Arrange – a mock Converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Null source should yield a null result.
        StringBuffer sbFromNull = CharacterArrayConversions.toStringBuffer(null, mockConverter);
        assertNull("Result should be null when the source object is null", sbFromNull);
    }

    @Test
    public void testToStringBuffer_withPrimitiveCharArray_convertedManually() {
        // Arrange – a mock Converter.
        Converter mockConverter = Mockito.mock(Converter.class);

        // The method does not accept primitive char[] directly, so we convert it
        // to a Character[] before invoking the method.
        char[] primitiveChars = new char[]{'h', 'e', 'l', 'l', 'o'};
        Character[] converted = new Character[primitiveChars.length];
        for (int i = 0; i < primitiveChars.length; i++) {
            converted[i] = primitiveChars[i];
        }

        StringBuffer sbFromPrimitive = CharacterArrayConversions.toStringBuffer(converted, mockConverter);
        assertNotNull("Result should not be null for a non‑null converted Character[]", sbFromPrimitive);
        assertEquals("hello", sbFromPrimitive.toString());
    }
}
