package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Create a mock Converter – the implementation under test does not use it for char/Character arrays,
        // but the method signature requires it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert a primitive char[] to a String.
        char[] primitiveArray = new char[] {'a', 'b', 'c'};
        String primitiveResult = CharacterArrayConversions.toString(primitiveArray, mockConverter);
        assertEquals("abc", primitiveResult);

        // 2. Convert a boxed Character[] to a String.
        Character[] boxedArray = new Character[] {'x', 'y', 'z'};
        String boxedResult = CharacterArrayConversions.toString(boxedArray, mockConverter);
        assertEquals("xyz", boxedResult);

        // 3. Verify that a null source yields null.
        assertNull(CharacterArrayConversions.toString(null, mockConverter));

        // 4. Verify that an empty primitive array yields an empty String.
        char[] emptyArray = new char[0];
        String emptyResult = CharacterArrayConversions.toString(emptyArray, mockConverter);
        assertEquals("", emptyResult);
    }
}
