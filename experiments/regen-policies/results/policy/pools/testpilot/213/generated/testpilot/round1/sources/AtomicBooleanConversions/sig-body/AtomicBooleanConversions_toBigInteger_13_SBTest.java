package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;

public class AtomicBooleanConversions_toBigInteger_13_SBTest {

    @Test
    public void testToBigInteger() {
        // true -> ONE
        AtomicBoolean trueAb = new AtomicBoolean(true);
        BigInteger resultTrue = AtomicBooleanConversions.toBigInteger(trueAb, null);
        assertEquals(BigInteger.ONE, resultTrue);

        // false -> ZERO (using a mock Converter to prove the argument is ignored)
        AtomicBoolean falseAb = new AtomicBoolean(false);
        Converter mockConverter = Mockito.mock(Converter.class);
        BigInteger resultFalse = AtomicBooleanConversions.toBigInteger(falseAb, mockConverter);
        assertEquals(BigInteger.ZERO, resultFalse);

        // non‑AtomicBoolean input should throw ClassCastException
        try {
            AtomicBooleanConversions.toBigInteger("not an AtomicBoolean", null);
            fail("Expected ClassCastException when passing a non‑AtomicBoolean object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}
