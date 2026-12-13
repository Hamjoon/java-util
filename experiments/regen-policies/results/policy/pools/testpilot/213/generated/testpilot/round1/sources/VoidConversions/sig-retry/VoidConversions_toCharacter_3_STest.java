package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class VoidConversions_toCharacter_3_STest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter that will be used only for the Character case.
        // The library calls the Converter for Character inputs, so we make it return the
        // original value to mimic the expected built‑in behaviour.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(isA(Character.class), eq(Character.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // 1. Direct Character instance – should be returned unchanged.
        Character fromChar = 'X';
        Character resultChar = VoidConversions.toCharacter(fromChar, mockConverter);
        assertEquals(Character.valueOf('X'), resultChar);
        // Verify that the converter was indeed used for this case.
        verify(mockConverter, times(1)).convert(eq(fromChar), eq(Character.class));

        // 2. Single‑character String – built‑in conversion, no converter call.
        String fromString = "Y";
        Character resultString = VoidConversions.toCharacter(fromString, mockConverter);
        assertEquals(Character.valueOf('Y'), resultString);
        // No additional interactions for the String case.
        verifyNoMoreInteractions(mockConverter);

        // 3. Numeric value – should be cast to char (e.g., 90 -> 'Z')
        Integer fromNumber = 90; // ASCII for 'Z'
        Character resultNumber = VoidConversions.toCharacter(fromNumber, mockConverter);
        assertEquals(Character.valueOf('Z'), resultNumber);
        // Still no extra converter usage.
        verifyNoMoreInteractions(mockConverter);

        // 4. Null input – should return null
        Character resultNull = VoidConversions.toCharacter(null, mockConverter);
        assertNull(resultNull);
        verifyNoMoreInteractions(mockConverter);

        // 5. Invalid String (length > 1) – should throw IllegalArgumentException
        try {
            VoidConversions.toCharacter("TooLong", mockConverter);
            fail("Expected IllegalArgumentException for multi‑character String");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
        // No converter interaction for the failing case either.
        verifyNoMoreInteractions(mockConverter);
    }
}
