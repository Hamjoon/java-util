package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NumberConversions_toShortZero_4_STest {

    @Test
    public void testToShortZero() {
        // 1. Null source should yield Short zero
        Short fromNull = NumberConversions.toShortZero(null, null);
        assertEquals(Short.valueOf((short) 0), fromNull);

        // 2. Direct Number conversion (Integer) should be cast correctly
        Short fromInt = NumberConversions.toShortZero(Integer.valueOf(123), null);
        assertEquals(Short.valueOf((short) 123), fromInt);

        // 3. String that represents a number should be parsed
        Short fromString = NumberConversions.toShortZero("45", null);
        assertEquals(Short.valueOf((short) 45), fromString);

        // 4. When the source is not directly convertible, the supplied Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Object customObj = new Object();
        Mockito.when(mockConverter.convert(customObj, Short.class))
               .thenReturn(Short.valueOf((short) 77));

        Short fromCustom = NumberConversions.toShortZero(customObj, mockConverter);
        assertEquals(Short.valueOf((short) 77), fromCustom);

        // 5. If the Converter returns null, the method should fall back to zero
        Object anotherObj = new Object();
        Mockito.when(mockConverter.convert(anotherObj, Short.class))
               .thenReturn(null);

        Short fromNullViaConverter = NumberConversions.toShortZero(anotherObj, mockConverter);
        assertEquals(Short.valueOf((short) 0), fromNullViaConverter);
    }
}
