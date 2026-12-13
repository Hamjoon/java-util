package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.TimeZone;

/**
 * Tests for {@link BigIntegerConversions#toLocalDate(Object, Converter)}.
 */
public class BigIntegerConversions_toLocalDate_9_SBTest {

    @Test
    public void testToLocalDate() {
        // Preserve the original default time‑zone and force UTC for deterministic results
        TimeZone original = TimeZone.getDefault();
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

            // Input: epoch millisecond 0 represented as a BigInteger
            BigInteger from = BigInteger.valueOf(0L);

            // Use a mock Converter to ensure the method does not delegate to it
            Converter mockConverter = Mockito.mock(Converter.class);

            // Exercise the method under test
            LocalDate result = BigIntegerConversions.toLocalDate(from, mockConverter);

            // Verify the expected LocalDate (1970‑01‑01) is returned
            assertEquals(LocalDate.of(1970, 1, 1), result);

            // Verify that the mock Converter was never interacted with
            Mockito.verifyZeroInteractions(mockConverter);
        } finally {
            // Restore the original default time‑zone
            TimeZone.setDefault(original);
        }
    }
}
