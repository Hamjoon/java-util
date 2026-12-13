package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigInteger;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MapConversions_toBigInteger_10_SBTest {

    @Test
    public void testToBigInteger() {
        // ------------------------------------------------------------
        // 1) When the source object is already a BigInteger it should be
        //    returned unchanged and the Converter must not be invoked.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger original = new BigInteger("789");
        BigInteger resultFromBigInt = MapConversions.toBigInteger(original, mockConverter);
        assertSame("Should return the original BigInteger instance", original, resultFromBigInt);
        // Updated for newer Mockito versions
        Mockito.verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) When the source object is a String the method should delegate to
        //    the supplied Converter.  We configure the mock to return a
        //    specific BigInteger for any String input.
        // ------------------------------------------------------------
        String numericString = "12345678901234567890";
        BigInteger expected = new BigInteger(numericString);
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(Mockito.eq(numericString), Mockito.eq(BigInteger.class)))
               .thenReturn(expected);

        BigInteger resultFromString = MapConversions.toBigInteger(numericString, mockConverter);
        assertEquals("Converted value must match the mock's return value", expected, resultFromString);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(numericString), Mockito.eq(BigInteger.class));

        // ------------------------------------------------------------
        // 3) When the source object is a Number (e.g., Long) the method should
        //    also delegate to the Converter.  Verify that the correct arguments
        //    are passed.
        // ------------------------------------------------------------
        Long longValue = 42L;
        BigInteger longConverted = BigInteger.valueOf(longValue);
        Mockito.reset(mockConverter);
        Mockito.when(mockConverter.convert(Mockito.eq(longValue), Mockito.eq(BigInteger.class)))
               .thenReturn(longConverted);

        BigInteger resultFromLong = MapConversions.toBigInteger(longValue, mockConverter);
        assertEquals("Long should be converted via the Converter", longConverted, resultFromLong);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(longValue), Mockito.eq(BigInteger.class));
    }
}
