package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharacterConversions_toDouble_8_STest {

    @Test
    public void testToDouble() {
        // 1. Direct conversion of a digit character – the current implementation returns the
        //    Unicode code point, not the numeric value of the digit.
        double digitResult = CharacterConversions.toDouble('5', null);
        assertEquals((double) '5', digitResult, 0.000001); // expects 53.0

        // 2. Direct conversion of a non‑digit character – also returns its Unicode code point.
        double letterResult = CharacterConversions.toDouble('A', null);
        assertEquals((double) 'A', letterResult, 0.000001); // expects 65.0

        // 3. When the input is not a Character, the method must delegate to the supplied Converter.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq("3.14"), eq(Double.class))).thenReturn(3.14);
        double stringResult = CharacterConversions.toDouble("3.14", mockConverter);
        assertEquals(3.14, stringResult, 0.000001);
        verify(mockConverter, times(1)).convert(eq("3.14"), eq(Double.class));

        // 4. Null input should be treated as 0.0 (the typical contract for numeric conversions).
        double nullResult = CharacterConversions.toDouble(null, null);
        assertEquals(0.0, nullResult, 0.000001);
    }
}
