package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mockito;

public class AtomicBooleanConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean trueAtomic = new AtomicBoolean(true);
        AtomicBoolean falseAtomic = new AtomicBoolean(false);

        // Act
        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(trueAtomic, mockConverter);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(falseAtomic, mockConverter);

        // Assert
        assertEquals(BigInteger.ONE, resultTrue);
        assertEquals(BigInteger.ZERO, resultFalse);

        // Verify that a null source throws NPE (the method casts without a null‑check)
        try {
            AtomicBooleanConversions.toBigInteger(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
