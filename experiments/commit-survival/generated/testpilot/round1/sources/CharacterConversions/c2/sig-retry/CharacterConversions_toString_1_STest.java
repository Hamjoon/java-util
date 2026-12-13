package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object() {
            @Override public String toString() { return "customObj"; }
        };
        // The converter should be asked to convert the custom object to a String.
        Mockito.when(mockConverter.convert(customObj, String.class)).thenReturn("converted-by-mock");

        // Act & Assert

        // 1. Null input should return null (no conversion attempted)
        assertNull(CharacterConversions.toString(null, mockConverter));
        // Verify that the converter was NOT invoked for a null value.
        Mockito.verify(mockConverter, Mockito.never()).convert(null, String.class);

        // 2. Input is already a String – should be returned unchanged, converter not used.
        String original = "already a string";
        assertSame(original, CharacterConversions.toString(original, mockConverter));
        // No conversion should have happened for the String case either.
        Mockito.verify(mockConverter, Mockito.never()).convert(original, String.class);

        // 3. Input is a Character – should be converted to a one‑character String.
        Character ch = 'Z';
        assertEquals("Z", CharacterConversions.toString(ch, mockConverter));
        // Still no interaction with the converter for primitive‑type handling.
        Mockito.verify(mockConverter, Mockito.never()).convert(ch, String.class);

        // 4. Input is a char[] – should be converted to a String containing the array contents.
        char[] chars = new char[] { 'h', 'e', 'l', 'l', 'o' };
        assertEquals("hello", CharacterConversions.toString(chars, mockConverter));
        // No converter interaction for char[] handling.
        Mockito.verify(mockConverter, Mockito.never()).convert(chars, String.class);

        // 5. Input is a custom object – the supplied converter should be invoked.
        String result = CharacterConversions.toString(customObj, mockConverter);
        assertEquals("converted-by-mock", result);
        // Verify that the mock was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(customObj, String.class);
    }
}
