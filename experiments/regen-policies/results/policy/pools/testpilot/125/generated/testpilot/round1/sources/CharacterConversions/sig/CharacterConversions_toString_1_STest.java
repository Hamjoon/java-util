package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that only knows how to turn an Integer into a String
        @SuppressWarnings("unchecked")
        Converter<String> mockConverter = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(123), Mockito.eq(String.class))).thenReturn("123");

        // 1. Direct Character – should be converted to a one‑character String without using the Converter
        String fromChar = CharacterConversions.toString('Z', mockConverter);
        assertThat(fromChar, is("Z"));
        // verify that the mock was not invoked for this simple case
        Mockito.verifyNoInteractions(mockConverter);

        // 2. Char array – should be concatenated into a String
        char[] chars = new char[] { 'a', 'b', 'c' };
        String fromCharArray = CharacterConversions.toString(chars, mockConverter);
        assertThat(fromCharArray, is("abc"));
        // still no interaction with the mock
        Mockito.verifyNoInteractions(mockConverter);

        // 3. Already a String – should be returned unchanged
        String original = "already a string";
        String fromString = CharacterConversions.toString(original, mockConverter);
        assertThat(fromString, sameInstance(original));
        Mockito.verifyNoInteractions(mockConverter);

        // 4. Null input – should return null (the method is expected to be null‑safe)
        String fromNull = CharacterConversions.toString(null, mockConverter);
        assertNull(fromNull);
        Mockito.verifyNoInteractions(mockConverter);

        // 5. An object that the Converter knows how to handle (Integer → String)
        String fromInteger = CharacterConversions.toString(123, mockConverter);
        assertThat(fromInteger, is("123"));
        // Verify that the mock Converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(123, String.class);
        // No further interactions
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
