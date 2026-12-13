package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toDouble(Object, Converter)}.
 */
public class CharacterConversions_toDouble_8_STest {

    @Test
    public void testToDouble() {
        // 1. Direct conversion of a Character containing a digit.
        //    The implementation converts the char to its Unicode code point,
        //    so '5' (U+0035) becomes 53.0.
        assertEquals(53.0, CharacterConversions.toDouble('5', null), 0.0);

        // 2. Conversion of a numeric String.
        assertEquals(3.14, CharacterConversions.toDouble("3.14", null), 0.0);

        // 3. Conversion of a Number instance (Integer).
        assertEquals(7.0, CharacterConversions.toDouble(Integer.valueOf(7), null), 0.0);

        // 4. Null input should be treated as 0.0 (the implementation returns 0.0 for null).
        assertEquals(0.0, CharacterConversions.toDouble(null, null), 0.0);

        // 5. When the source type is not natively supported, the method should delegate to the supplied Converter.
        //    Here we use a Boolean which CharacterConversions does not handle directly.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(Boolean.TRUE), Mockito.eq(Double.class))).thenReturn(1.0);

        double delegatedResult = CharacterConversions.toDouble(Boolean.TRUE, mockConverter);
        assertEquals(1.0, delegatedResult, 0.0);
        // Verify that the mock converter was actually invoked.
        Mockito.verify(mockConverter).convert(Boolean.TRUE, Double.class);
    }
}
