package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from OffsetDateTime – a non‑null Converter is
        //    required because the implementation accesses converter.getOptions()
        //    before checking the input type.
        // -----------------------------------------------------------------
        OffsetDateTime offsetDateTime = OffsetDateTime.of(2023, 5, 10,
                15, 30, 45, 0, ZoneOffset.UTC);
        LocalDateTime expectedFromOffset = offsetDateTime.toLocalDateTime();

        // Create a mock Converter that safely returns an empty options map.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        LocalDateTime actualFromOffset = OffsetDateTimeConversions.toLocalDateTime(offsetDateTime, mockConverter);
        assertEquals("Conversion from OffsetDateTime should yield its LocalDateTime part",
                expectedFromOffset, actualFromOffset);

        // -----------------------------------------------------------------
        // 2. Conversion of a non‑OffsetDateTime value using a supplied Converter.
        // -----------------------------------------------------------------
        String stringInput = "2023-06-01T10:20:30";
        LocalDateTime expectedFromString = LocalDateTime.of(2023, 6, 1, 10, 20, 30);

        // Stub the mock to return the expected LocalDateTime when asked.
        Mockito.when(mockConverter.convert(stringInput, LocalDateTime.class))
               .thenReturn(expectedFromString);

        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(stringInput, mockConverter);
        assertThat("When a Converter is supplied, it should be used for non‑OffsetDateTime values",
                actualFromString, is(expectedFromString));

        // -----------------------------------------------------------------
        // 3. Null input should return null (defensive check).
        // -----------------------------------------------------------------
        assertNull("Null input must result in null output",
                OffsetDateTimeConversions.toLocalDateTime(null, mockConverter));
    }
}
