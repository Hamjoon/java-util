package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toString(Object, Converter)}.
 */
public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the implementation under test does not use it for char[]/Character[])
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. char[] → String
        char[] primitiveArray = new char[] {'a', 'b', 'c'};
        String result = CharacterArrayConversions.toString(primitiveArray, mockConverter);
        assertEquals("abc", result);

        // 2. Character[] → String
        Character[] objectArray = new Character[] {'x', 'y', 'z'};
        result = CharacterArrayConversions.toString(objectArray, mockConverter);
        assertEquals("xyz", result);

        // 3. null input should yield null (no NPE)
        result = CharacterArrayConversions.toString(null, mockConverter);
        assertNull(result);

        // 4. Unsupported type (e.g., String) should also yield null
        result = CharacterArrayConversions.toString("unsupported", mockConverter);
        assertNull(result);
    }
}
