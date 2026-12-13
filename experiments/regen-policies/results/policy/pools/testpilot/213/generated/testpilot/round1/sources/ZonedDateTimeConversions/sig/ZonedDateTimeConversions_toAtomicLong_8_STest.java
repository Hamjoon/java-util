package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link ZonedDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toAtomicLong_8_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedEpochMilli = zdt.toInstant().toEpochMilli();

        // A mock Converter – the method under test does not need any conversion
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the static conversion method
        AtomicLong result = ZonedDateTimeConversions.toAtomicLong(zdt, mockConverter);

        // Assert – result must be a non‑null AtomicLong with the correct epoch milli value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong value should match the ZonedDateTime epoch milliseconds",
                     expectedEpochMilli, result.get());

        // Additional sanity checks: the method should also handle plain Number inputs
        Long plainNumber = 123456789L;
        AtomicLong numberResult = ZonedDateTimeConversions.toAtomicLong(plainNumber, mockConverter);
        assertNotNull(numberResult);
        assertEquals(plainNumber.longValue(), numberResult.get());

        // Verify that the mock Converter was never interacted with (conversion is direct)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
