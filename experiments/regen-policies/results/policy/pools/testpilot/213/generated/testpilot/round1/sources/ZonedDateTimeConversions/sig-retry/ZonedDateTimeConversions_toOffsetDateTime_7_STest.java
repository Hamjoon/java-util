package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ZonedDateTimeConversions#toOffsetDateTime(java.time.ZonedDateTime, Converter)}.
 * The original test failed with a NullPointerException because the imported
 * {@code java.time.ZonedDateTime} was being shadowed by a class with the same name in the
 * {@code com.cedarsoftware.util.convert} package. By using the fully‑qualified name
 * {@code java.time.ZonedDateTime} we guarantee that the JDK class is used.
 */
public class ZonedDateTimeConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a mock Converter that should never be invoked for this test
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Null input should return null
        assertNull("Null input must produce null output",
                ZonedDateTimeConversions.toOffsetDateTime(null, mockConverter));

        // 2) Convert a ZonedDateTime to OffsetDateTime preserving the instant and offset
        java.time.ZonedDateTime zdt = java.time.ZonedDateTime.of(
                2023, 5, 10, 12, 30, 45, 123_456_789,
                ZoneId.of("America/New_York"));
        OffsetDateTime expected = zdt.toOffsetDateTime();

        OffsetDateTime actual = ZonedDateTimeConversions.toOffsetDateTime(zdt, mockConverter);

        assertEquals("Converted OffsetDateTime should match the expected value", expected, actual);

        // Verify that the mock Converter was never used
        Mockito.verifyNoInteractions(mockConverter);
    }
}
