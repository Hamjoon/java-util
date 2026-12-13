package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigInteger;

import static org.mockito.Mockito.*;

public class MapConversions_toBigInteger_10_STest {

    @Test
    public void testToBigInteger() {
        // 1. Null input should return null
        assertNull(MapConversions.toBigInteger(null, null));

        // 2. Numeric input (Long) should be converted correctly
        BigInteger fromLong = MapConversions.toBigInteger(42L, null);
        assertEquals(BigInteger.valueOf(42L), fromLong);

        // 3. String numeric input should be parsed correctly
        BigInteger fromString = MapConversions.toBigInteger("12345678901234567890", null);
        assertEquals(new BigInteger("12345678901234567890"), fromString);

        // 4. When the object is not directly convertible, the supplied Converter must be used
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        BigInteger expected = new BigInteger("999");
        when(mockConverter.convert(eq(dummy), eq(BigInteger.class))).thenReturn(expected);

        BigInteger fromDummy = MapConversions.toBigInteger(dummy, mockConverter);
        assertThat("Converter should be invoked for non‑standard types", fromDummy, is(expected));
        verify(mockConverter, times(1)).convert(eq(dummy), eq(BigInteger.class));
    }
}
