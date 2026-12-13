package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigInteger;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class YearConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // 1. Direct conversion from a java.time.Year – no Converter needed.
        assertEquals(BigInteger.valueOf(10), YearConversions.toBigInteger(Year.of(10), null));

        // 2. Conversion from a numeric String – still no Converter needed.
        assertEquals(BigInteger.valueOf(12345), YearConversions.toBigInteger("12345", null));

        // 3. Conversion of an unsupported type should be delegated to the supplied Converter.
        //    We mock a Converter that pretends it can convert the unknown object to a Year (Year.of(42)).
        Object unknown = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        // YearConversions likely calls converter.convert(Object, Class) – we accept any Class argument.
        when(mockConverter.convert(eq(unknown), any())).thenReturn(Year.of(42));

        BigInteger fromMock = YearConversions.toBigInteger(unknown, mockConverter);
        assertEquals(BigInteger.valueOf(42), fromMock);

        // Verify that the mock was indeed invoked.
        verify(mockConverter, times(1)).convert(eq(unknown), any());
    }
}
