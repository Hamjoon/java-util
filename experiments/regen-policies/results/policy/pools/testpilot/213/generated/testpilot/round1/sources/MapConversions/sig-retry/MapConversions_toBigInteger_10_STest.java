package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.math.BigInteger;
import java.util.Collections;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapConversions_toBigInteger_10_STest {

    @Test
    public void testToBigInteger() {
        // 1. Null input should return null
        assertNull(MapConversions.toBigInteger(null, Collections.emptyMap()));

        // 2. Numeric input (Long) should be converted correctly
        BigInteger fromLong = MapConversions.toBigInteger(42L, Collections.emptyMap());
        assertEquals(BigInteger.valueOf(42L), fromLong);

        // 3. String numeric input should be parsed correctly
        BigInteger fromString = MapConversions.toBigInteger("12345678901234567890", Collections.emptyMap());
        assertEquals(new BigInteger("12345678901234567890"), fromString);

        // 4. When the object is not directly convertible, the supplied Converter must be used
        class Dummy {}
        Dummy dummy = new Dummy();

        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        BigInteger expected = new BigInteger("999");
        when(mockConverter.convert(eq(dummy), eq(BigInteger.class))).thenReturn(expected);

        BigInteger fromDummy = MapConversions.toBigInteger(dummy, mockConverter, Collections.emptyMap());
        assertThat("Converter should be invoked for non‑standard types", fromDummy, is(expected));
        verify(mockConverter, times(1)).convert(eq(dummy), eq(BigInteger.class));
    }
}
