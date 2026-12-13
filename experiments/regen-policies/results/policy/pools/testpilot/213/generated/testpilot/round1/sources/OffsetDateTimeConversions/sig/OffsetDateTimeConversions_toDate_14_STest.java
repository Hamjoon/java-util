package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link OffsetDateTimeConversions#toDate(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toDate_14_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1. Normal conversion from OffsetDateTime to java.util.Date
        // ------------------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 12, 34, 56, 123_000_000, ZoneOffset.UTC);
        Date expected = Date.from(odt.toInstant());

        // The Converter argument is not used by the implementation, but we pass a mock
        // to verify that it is indeed ignored (no interactions should happen).
        Converter mockConverter = Mockito.mock(Converter.class);

        Date actual = OffsetDateTimeConversions.toDate(odt, mockConverter);
        assertEquals("Converted Date should match the instant of the OffsetDateTime", expected, actual);

        // Verify that the mock converter was never called.
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Null input should result in null output
        // ------------------------------------------------------------
        Date nullResult = OffsetDateTimeConversions.toDate(null, mockConverter);
        assertNull("Converting a null value should return null", nullResult);
    }
}
