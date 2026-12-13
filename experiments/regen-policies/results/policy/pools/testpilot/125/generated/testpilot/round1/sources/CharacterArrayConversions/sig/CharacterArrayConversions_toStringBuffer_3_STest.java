package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuffer_3_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – a mock Converter (the method under test does not use it for the
        // supported source types, but the signature requires it).
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a primitive char[] to a StringBuffer.
        char[] primitiveChars = new char[]{'h', 'e', 'l', 'l', 'o'};
        StringBuffer sbFromPrimitive = CharacterArrayConversions.toStringBuffer(primitiveChars, mockConverter);
        assertNotNull("Result should not be null for a non‑null char[]", sbFromPrimitive);
        assertEquals("hello", sbFromPrimitive.toString());

        // 2. Convert an object Character[] to a StringBuffer.
        Character[] objectChars = new Character[]{'J', 'U', 'N', 'I', 'T'};
        StringBuffer sbFromObject = CharacterArrayConversions.toStringBuffer(objectChars, mockConverter);
        assertNotNull("Result should not be null for a non‑null Character[]", sbFromObject);
        assertEquals("JUNIT", sbFromObject.toString());

        // 3. Null source should yield a null result.
        StringBuffer sbFromNull = CharacterArrayConversions.toStringBuffer(null, mockConverter);
        assertNull("Result should be null when the source object is null", sbFromNull);
    }
}
