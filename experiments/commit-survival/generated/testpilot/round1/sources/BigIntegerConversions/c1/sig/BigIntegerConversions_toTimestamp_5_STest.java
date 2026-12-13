package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.sql.Timestamp;

/**
 * Tests for {@link BigIntegerConversions#toTimestamp(Object, Converter)}.
 */
public class BigIntegerConversions_toTimestamp_5_STest {

    @Test
    public void testToTimestamp() {
        // Arrange – a mock Converter that should never be invoked for the supported cases
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1️⃣ Convert a BigInteger representing epoch‑millis to Timestamp
        BigInteger epochMillis = new BigInteger("1622548800000"); // 2021‑06‑01T00:00:00Z
        Timestamp expected = new Timestamp(epochMillis.longValue());

        Timestamp actual = BigIntegerConversions.toTimestamp(epochMillis, mockConverter);
        assertEquals("BigInteger should be converted to Timestamp using its long value", expected, actual);

        // Verify that the mock Converter was not used for the direct conversion path
        Mockito.verifyZeroInteractions(mockConverter);

        // 2️⃣ Convert a null source – should yield null without invoking the converter
        assertNull("Null input must return null", BigIntegerConversions.toTimestamp(null, mockConverter));
        // No additional interactions should have occurred
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
