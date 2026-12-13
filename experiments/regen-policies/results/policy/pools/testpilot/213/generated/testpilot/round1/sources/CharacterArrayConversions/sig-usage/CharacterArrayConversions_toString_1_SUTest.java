package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class CharacterArrayConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // ----- 1. char[] handling (no Converter usage) -----
        char[] primitiveArray = new char[] { 'h', 'e', 'l', 'l', 'o' };
        // Converter can be null or a mock – it should not be invoked for primitive char[]
        String resultFromPrimitive = CharacterArrayConversions.toString(primitiveArray, null);
        assertThat(resultFromPrimitive, is("hello"));

        // ----- 2. Character[] handling (Converter should be used) -----
        Character[] objectArray = new Character[] { 'w', 'o', 'r', 'l', 'd' };
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);

        // Stub the converter so that it returns the character's string representation
        when(mockConverter.convert(any(), eq(String.class))).thenAnswer(invocation -> {
            Character ch = (Character) invocation.getArgument(0);
            return ch.toString();
        });

        String resultFromObject = CharacterArrayConversions.toString(objectArray, mockConverter);
        assertThat(resultFromObject, is("world"));

        // Verify that the converter was called exactly once per element
        verify(mockConverter, times(objectArray.length)).convert(any(), eq(String.class));
        // Ensure no extra interactions
        verifyNoMoreInteractions(mockConverter);
    }
}
