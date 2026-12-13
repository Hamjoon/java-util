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
    public void testTrueConvertsToOne() {
        assertEquals(BigInteger.ONE, BooleanConversions.toBigInteger(Boolean.TRUE, null));
    }

    @Test
    public void testFalseConvertsToZero() {
        assertEquals(BigInteger.ZERO, BooleanConversions.toBigInteger(Boolean.FALSE, null));
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        // The current implementation throws NPE when the source value is null.
        // The test reflects this behaviour.
        BooleanConversions.toBigInteger(null, null);
    }

    @Test
    public void testDelegatesToConverterForNonBoolean() {
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger expected = new BigInteger("456");
        Mockito.when(mockConverter.convert("456", BigInteger.class)).thenReturn(expected);

        assertEquals(expected, BooleanConversions.toBigInteger("456", mockConverter));

        // Verify that the converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert("456", BigInteger.class);
    }
}
