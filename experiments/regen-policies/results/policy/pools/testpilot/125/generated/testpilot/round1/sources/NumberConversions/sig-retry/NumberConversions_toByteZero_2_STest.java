package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentMatchers;

public class NumberConversions_toByteZero_2_STest {

    @Test
    public void testToByteZero() {
        // Arrange: create a mock Converter
        Converter converter = Mockito.mock(Converter.class);

        // Successful conversion: "123" -> (byte)123
        Mockito.when(converter.convert(
                ArgumentMatchers.eq("123"),
                ArgumentMatchers.any(Class.class)))
                .thenReturn(Byte.valueOf((byte) 123));

        Byte success = NumberConversions.toByteZero("123", converter);
        assertEquals(Byte.valueOf((byte) 123), success);

        // Null input should yield zero
        Byte nullResult = NumberConversions.toByteZero(null, converter);
        assertEquals(Byte.valueOf((byte) 0), nullResult);

        // Conversion that throws an exception should also yield zero
        Mockito.when(converter.convert(
                ArgumentMatchers.eq("bad"),
                ArgumentMatchers.any(Class.class)))
                .thenThrow(new IllegalArgumentException());

        Byte exceptionResult = NumberConversions.toByteZero("bad", converter);
        assertEquals(Byte.valueOf((byte) 0), exceptionResult);
    }
}
