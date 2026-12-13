package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import java.time.Year;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toBigInteger(Object, Converter)}.
 */
public class YearConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // Direct conversion from an Integer – no Converter needed.
        assertEquals(BigInteger.valueOf(2020), YearConversions.toBigInteger(2020, null));

        // Conversion from a numeric String – still no Converter needed.
        assertEquals(BigInteger.valueOf(1999), YearConversions.toBigInteger("1999", null));

        // Negative numbers should be handled correctly.
        assertEquals(BigInteger.valueOf(-5), YearConversions.toBigInteger(-5, null));

        // Use a mock Converter to verify that the method delegates to the Converter when it cannot
        // handle the input directly. We assume YearConversions ultimately calls
        // converter.convert(Object, Year.class) to obtain a Year instance.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Year.class)))
               .thenReturn(Year.of(1234));

        // Pass an object that YearConversions cannot interpret on its own, forcing it to use the mock.
        Object unknownInput = new Object();
        BigInteger result = YearConversions.toBigInteger(unknownInput, mockConverter);

        // The result should be the BigInteger representation of the year supplied by the mock.
        assertEquals(BigInteger.valueOf(1234), result);

        // Verify that the mock was indeed invoked with the correct target type.
        Mockito.verify(mockConverter).convert(Mockito.eq(unknownInput), Mockito.eq(Year.class));
    }
}
