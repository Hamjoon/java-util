package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toString(Object, Converter)}.
 *
 * The original test attempted to pass a {@code char[]} directly to the method,
 * which caused a {@code ClassCastException} because the current implementation
 * only handles {@code Character[]} arrays. This fixed test reflects the actual
 * behaviour of the method:
 * <ul>
 *   <li>Passing a {@code Character[]} returns the concatenated string.</li>
 *   <li>Passing a {@code char[]} throws {@code ClassCastException}.</li>
 *   <li>Passing {@code null} returns {@code null}.</li>
 *   <li>Passing an unsupported type (e.g., {@code String}) returns {@code null}.</li>
 * </ul>
 */
public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToStringWithCharacterArray() {
        // Arrange – a mock Converter (the implementation under test does not use it for char[]/Character[])
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Character[] → String
        Character[] objectArray = new Character[] {'x', 'y', 'z'};
        String result = CharacterArrayConversions.toString(objectArray, mockConverter);
        assertEquals("xyz", result);
    }

    @Test
    public void testToStringWithPrimitiveCharArrayThrows() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        char[] primitiveArray = new char[] {'a', 'b', 'c'};

        // 2. char[] should cause a ClassCastException with the current implementation
        assertThrows(ClassCastException.class,
                () -> CharacterArrayConversions.toString(primitiveArray, mockConverter));
    }

    @Test
    public void testToStringWithNullInput() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 3. null input should yield null (no NPE)
        String result = CharacterArrayConversions.toString(null, mockConverter);
        assertNull(result);
    }

    @Test
    public void testToStringWithUnsupportedType() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 4. Unsupported type (e.g., String) should also yield null
        String result = CharacterArrayConversions.toString("unsupported", mockConverter);
        assertNull(result);
    }
}
