package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

public class NumberConversions_floatingPointToBigInteger_21_SBTest {

    @Test
    public void testFloatingPointToBigInteger() {
        // Positive double – should be floored
        assertEquals(new BigInteger("123"),
                NumberConversions.floatingPointToBigInteger(123.456, null));

        // Negative double – should be ceiled
        assertEquals(new BigInteger("-123"),
                NumberConversions.floatingPointToBigInteger(-123.456, null));

        // Positive whole number – unchanged
        assertEquals(new BigInteger("789"),
                NumberConversions.floatingPointToBigInteger(789.0, null));

        // Negative whole number – unchanged
        assertEquals(new BigInteger("-789"),
                NumberConversions.floatingPointToBigInteger(-789.0, null));

        // Float value – should be treated like a double and floored
        assertEquals(new BigInteger("42"),
                NumberConversions.floatingPointToBigInteger(42.9f, null));

        // String value converted via a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert("100.9", Double.class)).thenReturn(100.9);
        assertEquals(new BigInteger("100"),
                NumberConversions.floatingPointToBigInteger("100.9", mockConverter));
    }
}
