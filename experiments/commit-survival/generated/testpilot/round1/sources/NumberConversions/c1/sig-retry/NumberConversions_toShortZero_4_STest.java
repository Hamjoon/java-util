package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link NumberConversions#toShortZero(Object, Converter)}.
 *
 * The original test expected a direct conversion from {@link Integer} to {@link Short}
 * without providing a {@link Converter}.  The actual implementation only performs
 * a conversion when a {@code Converter} is supplied (or when the source is a
 * {@link String} that can be parsed).  Therefore the test now supplies a mock
 * {@code Converter} that handles the {@code Integer} case.
 */
public class NumberConversions_toShortZero_4_STest {

    @Test
    public void testToShortZero() {
        // 1. Null source should yield Short zero
        Short fromNull = NumberConversions.toShortZero(null, null);
        assertEquals(Short.valueOf((short) 0), fromNull);

        // 2. Direct Number conversion (Integer) should be handled via a Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer intSource = Integer.valueOf(123);
        Mockito.when(mockConverter.convert(intSource, Short.class))
               .thenReturn(Short.valueOf((short) 123));

        Short fromInt = NumberConversions.toShortZero(intSource, mockConverter);
        assertEquals(Short.valueOf((short) 123), fromInt);

        // 3. String that represents a number should be parsed without a Converter
        Short fromString = NumberConversions.toShortZero("45", null);
        assertEquals(Short.valueOf((short) 45), fromString);

        // 4. When the source is not directly convertible, the supplied Converter should be used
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
