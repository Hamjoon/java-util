package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for NumberConversions.integerTypeToBigInteger(Object, Converter)
 */
public class NumberConversions_integerTypeToBigInteger_16_SBTest {

    @Test
    public void testIntegerTypeToBigInteger() {
        // 1. Direct conversion of standard integer types (no Converter needed)
        Object[] integerValues = {
                (byte) 7,
                (short) 123,
                456,                // int
                789L                // long
        };

        for (Object val : integerValues) {
            BigInteger expected = BigInteger.valueOf(((Number) val).longValue());
            BigInteger actual = NumberConversions.integerTypeToBigInteger(val, null);
            assertThat("Conversion of " + val.getClass().getSimpleName(),
                    actual, is(equalTo(expected)));
        }

        // 2. Conversion when the source object is not a Number but a Converter is supplied.
        //    The mock Converter will be asked to convert the source object to a Long.
        Object nonNumericSource = new Object(); // any object that is not a Number
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate the converter returning a specific long value when asked to convert.
        Mockito.when(mockConverter.convert(Mockito.eq(nonNumericSource), Mockito.eq(Long.class)))
               .thenReturn(42L);

        BigInteger expectedFromConverter = BigInteger.valueOf(42L);
        BigInteger actualFromConverter = NumberConversions.integerTypeToBigInteger(nonNumericSource, mockConverter);
        assertThat("Conversion via Converter should yield 42", actualFromConverter,
                is(equalTo(expectedFromConverter)));

        // Verify that the mock was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(nonNumericSource), Mockito.eq(Long.class));
    }
}
