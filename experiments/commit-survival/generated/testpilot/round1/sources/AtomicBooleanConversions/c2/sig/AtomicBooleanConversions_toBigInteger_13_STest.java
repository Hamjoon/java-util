package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import com.cedarsoftware.util.convert.Converter;

public class AtomicBooleanConversions_toBigInteger_13_STest {

    @Test
    public void testToBigInteger() {
        // Arrange
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class); // not used by the method but required by signature

        // Act
        BigInteger trueResult = AtomicBooleanConversions.toBigInteger(trueAtomic, mockConverter);
        BigInteger falseResult = AtomicBooleanConversions.toBigInteger(falseAtomic, mockConverter);

        // Assert
        assertEquals("AtomicBoolean true should convert to BigInteger 1", BigInteger.ONE, trueResult);
        assertEquals("AtomicBoolean false should convert to BigInteger 0", BigInteger.ZERO, falseResult);
    }
}
