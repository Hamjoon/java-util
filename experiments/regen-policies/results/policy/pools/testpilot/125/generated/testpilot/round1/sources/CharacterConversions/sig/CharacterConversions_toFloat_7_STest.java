package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toFloat_7_STest {

    @Test
    public void testToFloat() {
        // Mock a Converter that will be used for an unknown type
        Converter mockConverter = mock(Converter.class);
        class Dummy {}
        Dummy dummy = new Dummy();
        when(mockConverter.convert(dummy, Float.class)).thenReturn(7.5f);

        // 1. Conversion of a Character – should return its Unicode code point as float
        float charResult = CharacterConversions.toFloat('A', mockConverter);
        assertEquals(65.0f, charResult, 0.00001f); // 'A' == 65

        // 2. Conversion of a Number – should use Number.floatValue()
        float intResult = CharacterConversions.toFloat(Integer.valueOf(42), mockConverter);
        assertEquals(42.0f, intResult, 0.00001f);

        // 3. Conversion of an unknown type – should delegate to the Converter
        float dummyResult = CharacterConversions.toFloat(dummy, mockConverter);
        assertEquals(7.5f, dummyResult, 0.00001f);
        // Verify that the mock was called exactly once with the dummy instance
        verify(mockConverter, times(1)).convert(dummy, Float.class);
    }
}
