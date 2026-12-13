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

        // Verify that a non‑AtomicBoolean argument results in a ClassCastException
        try {
            AtomicBooleanConversions.toBigInteger("not an AtomicBoolean", mockConverter);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // Expected exception
        }
    }
}
