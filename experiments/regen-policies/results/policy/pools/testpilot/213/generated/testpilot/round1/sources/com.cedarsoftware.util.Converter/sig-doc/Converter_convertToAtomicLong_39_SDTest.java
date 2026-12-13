package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicLong;
import java.math.BigInteger;

public class Converter_convertToAtomicLong_39_SDTest {

    @Test
    public void testConvertToAtomicLong() {
        // null input should return null
        assertNull(Converter.convertToAtomicLong(null));

        // Long input
        AtomicLong fromLong = Converter.convertToAtomicLong(123L);
        assertNotNull(fromLong);
        assertEquals(123L, fromLong.get());

        // Integer input
        AtomicLong fromInt = Converter.convertToAtomicLong(456);
        assertNotNull(fromInt);
        assertEquals(456L, fromInt.get());

        // String input
        AtomicLong fromString = Converter.convertToAtomicLong("789");
        assertNotNull(fromString);
        assertEquals(789L, fromString.get());

        // BigInteger input
        AtomicLong fromBigInt = Converter.convertToAtomicLong(new BigInteger("101112"));
        assertNotNull(fromBigInt);
        assertEquals(101112L, fromBigInt.get());

        // Already an AtomicLong – should return the same instance
        AtomicLong original = new AtomicLong(131415L);
        AtomicLong fromAtomic = Converter.convertToAtomicLong(original);
        assertSame("Should return the original AtomicLong instance", original, fromAtomic);

        // Non‑convertible type should throw an IllegalArgumentException
        try {
            Converter.convertToAtomicLong(new Object());
            fail("Expected IllegalArgumentException for non‑convertible type");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
