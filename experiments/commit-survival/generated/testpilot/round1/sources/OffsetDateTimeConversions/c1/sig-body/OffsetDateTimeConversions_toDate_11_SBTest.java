package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDate_11_SBTest {

    @Test
    public void testToDate() {
        // Arrange: a deterministic OffsetDateTime instance
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 12, 34, 56, 123_456_789, ZoneOffset.UTC);
        // Expected Date is based on the epoch‑millisecond value of the OffsetDateTime
        Date expected = new Date(odt.toInstant().toEpochMilli());

        // Use a mock Converter to verify that the conversion logic does NOT delegate to it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Date actual = OffsetDateTimeConversions.toDate(odt, mockConverter);

        // Assert: the returned Date matches the expected value
        assertEquals("The Date returned by toDate should match the epoch‑millisecond conversion of the OffsetDateTime",
                     expected, actual);

        // Verify that the mock Converter was never used (the method should handle OffsetDateTime directly)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
