package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShortZero(Object, Converter)}.
 */
public class NumberConversions_toShortZero_4_STest {

    @Test
    public void testToShortZero() {
        // 1. Direct numeric conversion (Integer -> Short)
        Short fromInteger = NumberConversions.toShortZero(Integer.valueOf(123), null);
        assertEquals(Short.valueOf((short) 123), fromInteger);

        // 2. Null source returns zero
        Short fromNull = NumberConversions.toShortZero(null, null);
        assertEquals(Short.valueOf((short) 0), fromNull);

        // 3. String that can be parsed as a number
        Short fromString = NumberConversions.toShortZero("45", null);
        assertEquals(Short.valueOf((short) 45), fromString);

        // 4. Non‑convertible object – delegate to a Converter mock
        Converter mockConverter = Mockito.mock(Converter.class);
        Object nonConvertible = new Object();

        // The Converter API is convert(Object source, Class<T> targetClass)
        Mockito.when(mockConverter.convert(nonConvertible, Short.class))
               .thenReturn(Short.valueOf((short) 7));

        Short fromMock = NumberConversions.toShortZero(nonConvertible, mockConverter);
        assertEquals(Short.valueOf((short) 7), fromMock);

        // Verify that the mock was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(nonConvertible, Short.class);
    }
}
