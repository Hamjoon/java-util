package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.math.BigInteger;

public class NumberConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // Mock Converter – not used by the implementation but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Simple numeric types
        assertEquals((short) 123, NumberConversions.toShort(Integer.valueOf(123), mockConverter));
        assertEquals((short) 12345, NumberConversions.toShort(Long.valueOf(12345L), mockConverter));
        assertEquals((short) 12, NumberConversions.toShort(Double.valueOf(12.9), mockConverter));
        assertEquals((short) -123, NumberConversions.toShort(Short.valueOf((short) -123), mockConverter));
        assertEquals((short) 7, NumberConversions.toShort(Byte.valueOf((byte) 7), mockConverter));

        // Big numbers
        assertEquals((short) -32768, NumberConversions.toShort(new BigDecimal("-32768.99"), mockConverter));
        assertEquals((short) 0, NumberConversions.toShort(new BigInteger("0"), mockConverter));

        // Overflow – shortValue() truncates higher bits
        assertEquals((short) (40000 - 65536), NumberConversions.toShort(Integer.valueOf(40000), mockConverter));

        // Null argument should throw NullPointerException
        try {
            NumberConversions.toShort(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }

        // Non‑Number argument should throw ClassCastException
        try {
            NumberConversions.toShort("123", mockConverter);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
