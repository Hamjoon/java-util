package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import org.mockito.Mockito;

public class BooleanConversions_toBigInteger_9_SBTest {

    @Test
    public void testToBigInteger() {
        // true should map to BigInteger.ONE
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals(BigInteger.ONE,
                BooleanConversions.toBigInteger(Boolean.TRUE, mockConverter));

        // false should map to BigInteger.ZERO
        assertEquals(BigInteger.ZERO,
                BooleanConversions.toBigInteger(Boolean.FALSE, null));

        // non‑Boolean input must result in a ClassCastException
        try {
            BooleanConversions.toBigInteger("not a boolean", null);
            fail("Expected ClassCastException for non‑Boolean input");
        } catch (ClassCastException expected) {
            // expected path – test passes
        }
    }
}
