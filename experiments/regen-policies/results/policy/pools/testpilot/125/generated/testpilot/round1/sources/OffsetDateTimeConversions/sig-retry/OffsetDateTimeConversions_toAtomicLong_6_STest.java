package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toAtomicLong_6_STest {

    @Test
    public void testToAtomicLong() {
        // ------------------------------------------------------------
        // 1) Direct conversion from an OffsetDateTime instance.
        // ------------------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(
                2021, 5, 15,               // year, month, day
                12, 30, 45, 123_456_789,   // hour, minute, second, nano
                ZoneOffset.ofHoursMinutes(2, 0)); // +02:00

        long expectedEpochMilli = odt.toInstant().toEpochMilli();

        AtomicLong directResult = OffsetDateTimeConversions.toAtomicLong(odt, null);
        assertNotNull("Result must not be null", directResult);
        assertEquals("AtomicLong value should match epoch milliseconds of the OffsetDateTime",
                expectedEpochMilli, directResult.get());

        // ------------------------------------------------------------
        // 2) Conversion via a Converter when the source object is not an OffsetDateTime.
        // ------------------------------------------------------------
        // Simulate a scenario where the caller supplies a String and expects the
        // Converter to turn it into an OffsetDateTime before the atomic conversion.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(
                Mockito.eq("2021-05-15T12:30:45+02:00"),
                Mockito.eq(OffsetDateTime.class)))
               .thenReturn(odt);

        AtomicLong viaConverterResult = OffsetDateTimeConversions.toAtomicLong(
                "2021-05-15T12:30:45+02:00", mockConverter);
        assertNotNull("Result via converter must not be null", viaConverterResult);
        assertEquals("AtomicLong value via converter should match the same epoch milliseconds",
                expectedEpochMilli, viaConverterResult.get());

        // Verify that the converter was actually invoked with the expected arguments.
        Mockito.verify(mockConverter).convert(
                "2021-05-15T12:30:45+02:00", OffsetDateTime.class);
    }
}
