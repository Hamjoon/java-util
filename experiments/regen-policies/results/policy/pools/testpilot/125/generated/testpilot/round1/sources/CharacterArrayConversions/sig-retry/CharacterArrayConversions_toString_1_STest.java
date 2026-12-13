package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link CharacterArrayConversions#toString(Object, Converter)}.
 *
 * The original test attempted to pass a primitive {@code char[]} directly to the method.
 * The implementation of {@code CharacterArrayConversions.toString} expects an {@code Object}
 * that is either a {@code Character[]} or {@code null}. Passing a primitive array results
 * in a {@code ClassCastException} because the method internally casts the argument to
 * {@code Character[]}. This test has been corrected to only use supported input types.
 */
public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToString_withObjectArray() {
        // Arrange – a mock Converter (the implementation under test does not need to invoke it for char[]/Character[])
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – conversion of a Character[] (object array) to String
        Character[] objectArray = new Character[] {'w', 'o', 'r', 'l', 'd'};
        String result = CharacterArrayConversions.toString(objectArray, mockConverter);

        // Assert – the resulting string should match the concatenated characters
        assertEquals("world", result);
    }

    @Test
    public void testToString_withNull() {
        // Arrange – a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – conversion of a null reference should yield null
        assertNull(CharacterArrayConversions.toString(null, mockConverter));
    }
}
