package com.cedarsoftware.util.convert;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Instant;

/**
 * Tests for {@link BigIntegerConversions#toTimestamp(Object, Converter)}.
 */
public class BigIntegerConversions_toTimestamp_5_SBTest {

    @Test
    public void testToTimestamp() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Null input should return null
        assertNull("Null source must produce null Timestamp", BigIntegerConversions.toTimestamp(null, mockConverter));

        // 2) Convert a known epoch‑millisecond value supplied as a BigInteger
        //    1622548800000L = 2021‑06‑01T12:00:00Z
        BigInteger epochMillis = new BigInteger("1622548800000");
        Timestamp expected = new Timestamp(1622548800000L);
        Timestamp actual = BigIntegerConversions.toTimestamp(epochMillis, mockConverter);
        assertEquals("Timestamp from BigInteger epoch millis is incorrect", expected, actual);

        // 3) Verify that the supplied Converter is not consulted for this conversion path
        Mockito.verifyNoInteractions(mockConverter);
    }
}
