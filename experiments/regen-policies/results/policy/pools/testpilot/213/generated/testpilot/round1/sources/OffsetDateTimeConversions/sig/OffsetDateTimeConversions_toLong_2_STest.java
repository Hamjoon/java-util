package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link OffsetDateTimeConversions#toLong(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // ----- Scenario 1: direct OffsetDateTime instance -----
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 123_000_000,   // hour, minute, second, nanosecond (123 ms)
                ZoneOffset.UTC);
        long expected = odt.toInstant().toEpochMilli();

        // Call the method under test with a real OffsetDateTime and a null converter
        long actualFromOdt = OffsetDateTimeConversions.toLong(odt, null);
        assertEquals("Conversion from OffsetDateTime should yield epoch milli", expected, actualFromOdt);

        // ----- Scenario 2: String representation delegated to a Converter -----
        // Prepare a mock Converter that knows how to turn the ISO‑8601 string into the same OffsetDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        String isoString = "2023-05-10T12:34:56.123Z";
        Mockito.when(mockConverter.convert(isoString, OffsetDateTime.class)).thenReturn(odt);

        // Call the method under test with the string and the mock converter
        long actualFromString = OffsetDateTimeConversions.toLong(isoString, mockConverter);
        assertEquals("Conversion from ISO‑8601 string via Converter should yield epoch milli",
                expected, actualFromString);

        // Verify that the mock was used exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(isoString, OffsetDateTime.class);
    }
}
