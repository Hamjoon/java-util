package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link AtomicBooleanConversions#toBigInteger(Object, Converter)}.
 */
public class AtomicBooleanConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange – create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert true and false AtomicBooleans
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(trueAtomic, mockConverter);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(falseAtomic, mockConverter);

        // Assert – true should become 1, false should become 0
        assertEquals("AtomicBoolean true should convert to BigInteger.ONE", BigInteger.ONE, resultTrue);
        assertEquals("AtomicBoolean false should convert to BigInteger.ZERO", BigInteger.ZERO, resultFalse);

        // Verify that the Converter was never touched (the conversion is independent of it)
        Mockito.verifyNoInteractions(mockConverter);
    }
}
