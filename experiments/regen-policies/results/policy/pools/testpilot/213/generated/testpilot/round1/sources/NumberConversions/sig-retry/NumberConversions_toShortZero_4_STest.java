package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toShortZero(Object, Converter)}.
 */
public class NumberConversions_toShortZero_4_STest {

    @Test
    public void testToShortZero() {
        // 1. Null input should yield zero.
        Short fromNull = NumberConversions.toShortZero(null, null);
        assertEquals(Short.valueOf((short) 0), fromNull);

        // 2. Direct numeric conversion.
        Short fromInt = NumberConversions.toShortZero(Integer.valueOf(123), null);
        assertEquals(Short.valueOf((short) 123), fromInt);

        // 3. String conversion.
        Short fromString = NumberConversions.toShortZero("45", null);
        assertEquals(Short.valueOf((short) 45), fromString);

        // 4. Boolean true → 1, false → 0.
        Short fromTrue = NumberConversions.toShortZero(Boolean.TRUE, null);
        assertEquals(Short.valueOf((short) 1), fromTrue);
        Short fromFalse = NumberConversions.toShortZero(Boolean.FALSE, null);
        assertEquals(Short.valueOf((short) 0), fromFalse);

        // 5. Custom conversion via a supplied Converter.
        class Dummy {}
        Dummy dummy = new Dummy();
        Converter mockConverter = Mockito.mock(Converter.class);
        // correct argument order: (source, targetClass)
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(Short.class)))
               .thenReturn((short) 7);
        Short fromDummy = NumberConversions.toShortZero(dummy, mockConverter);
        assertEquals(Short.valueOf((short) 7), fromDummy);

        // 6. Converter throws – method should fall back to zero.
        Dummy badDummy = new Dummy();
        Mockito.when(mockConverter.convert(Mockito.eq(badDummy), Mockito.eq(Short.class)))
               .thenThrow(new RuntimeException("conversion failure"));
        Short fromBad = NumberConversions.toShortZero(badDummy, mockConverter);
        assertEquals(Short.valueOf((short) 0), fromBad);
    }
}
