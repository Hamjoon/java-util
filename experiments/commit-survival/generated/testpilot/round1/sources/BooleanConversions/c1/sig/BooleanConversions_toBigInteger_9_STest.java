package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toBigInteger(Object, Converter)}.
 */
public class BooleanConversions_toBigInteger_9_STest {

    @Test
    public void testToBigInteger() {
        // Boolean true should become BigInteger.ONE
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, null));

        // Boolean false should become BigInteger.ZERO
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, null));

        // Null input should return null (no conversion possible)
        assertNull(BooleanConversions.toBigInteger(null, null));

        // Non‑Boolean values should be delegated to the supplied Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expected = new BigInteger("456");
        Mockito.when(mockConverter.convert("456", BigInteger.class)).thenReturn(expected);

        assertEquals(expected, BooleanConversions.toBigInteger("456", mockConverter));

        // Verify that the converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert("456", BigInteger.class);
    }
}
