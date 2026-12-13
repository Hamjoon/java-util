package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

/**
 * Tests for {@link StringConversions#toLocalDate(Object, Converter)}.
 */
public class StringConversions_toLocalDate_29_STest {

    @Test
    public void testToLocalDate() {
        // Arrange – a mock Converter (not used by the current implementation but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from an ISO‑8601 string
        LocalDate fromString = StringConversions.toLocalDate("2023-08-15", mockConverter);
        assertEquals(LocalDate.of(2023, 8, 15), fromString);

        // 2. Convert from a java.util.Date (UTC midnight)
        Date utilDate = Date.from(Instant.parse("2023-08-15T00:00:00Z"));
        LocalDate fromDate = StringConversions.toLocalDate(utilDate, mockConverter);
        assertEquals(LocalDate.of(2023, 8, 15), fromDate);

        // 3. Convert from an existing LocalDate (should be returned unchanged)
        LocalDate original = LocalDate.of(2022, 12, 31);
        LocalDate fromLocalDate = StringConversions.toLocalDate(original, mockConverter);
        assertEquals(original, fromLocalDate);

        // 4. Convert from null (should return null)
        assertNull(StringConversions.toLocalDate(null, mockConverter));
    }
}
