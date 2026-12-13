package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the implementation under test does not need to invoke it for char[]/Character[])
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – conversion of a primitive char[] to String
        char[] primitiveArray = new char[] {'h', 'e', 'l', 'l', 'o'};
        String primitiveResult = CharacterArrayConversions.toString(primitiveArray, mockConverter);
        assertEquals("hello", primitiveResult);

        // Act & Assert – conversion of a Character[] (object array) to String
        Character[] objectArray = new Character[] {'w', 'o', 'r', 'l', 'd'};
        String objectResult = CharacterArrayConversions.toString(objectArray, mockConverter);
        assertEquals("world", objectResult);

        // Act & Assert – conversion of a null reference should yield null
        assertNull(CharacterArrayConversions.toString(null, mockConverter));
    }
}
