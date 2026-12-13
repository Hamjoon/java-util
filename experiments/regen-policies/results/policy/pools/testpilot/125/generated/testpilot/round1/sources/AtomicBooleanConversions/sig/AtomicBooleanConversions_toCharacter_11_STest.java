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
        // Direct conversion from AtomicBoolean true -> 'T'
        Character trueChar = AtomicBooleanConversions.toCharacter(new AtomicBoolean(true), null);
        assertEquals(Character.valueOf('T'), trueChar);

        // Direct conversion from AtomicBoolean false -> 'F'
        Character falseChar = AtomicBooleanConversions.toCharacter(new AtomicBoolean(false), null);
        assertEquals(Character.valueOf('F'), falseChar);

        // When the source object is not an AtomicBoolean, the supplied Converter should be used.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert("fallback", Character.class)).thenReturn('X');

        Character fallbackChar = AtomicBooleanConversions.toCharacter("fallback", mockConverter);
        assertEquals(Character.valueOf('X'), fallbackChar);
        verify(mockConverter, times(1)).convert("fallback", Character.class);
    }
}
