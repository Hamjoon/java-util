package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class AtomicBooleanConversions_toCharacter_11_STest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter that will be passed to every call.
        // It will only be used for the fallback conversion; the AtomicBoolean
        // conversions should never invoke it.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("fallback", Character.class)).thenReturn('X');

        // Direct conversion from AtomicBoolean true -> 'T'
        Character trueChar = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), mockConverter);
        assertEquals(Character.valueOf('T'), trueChar);

        // Direct conversion from AtomicBoolean false -> 'F'
        Character falseChar = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), mockConverter);
        assertEquals(Character.valueOf('F'), falseChar);

        // Verify that the mock Converter has not been used for the AtomicBoolean cases.
        verify(mockConverter, never()).convert(any(), eq(Character.class));

        // When the source object is not an AtomicBoolean, the supplied Converter should be used.
        Character fallbackChar = AtomicBooleanConversions.toCharacter("fallback", mockConverter);
        assertEquals(Character.valueOf('X'), fallbackChar);
        verify(mockConverter, times(1)).convert("fallback", Character.class);
    }
}
