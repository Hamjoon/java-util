package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toInstant(Object, Converter)}.
 */
public class DateConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // --------------------------------------------------------------------
        // 1) Direct conversion of a java.util.Date (no Converter needed)
        // --------------------------------------------------------------------
        long epochMillis = 1_622_548_800_000L; // 2021-06-01T12:00:00Z
        Date javaDate = new Date(epochMillis);
        Instant expectedFromDate = Instant.ofEpochMilli(epochMillis);

        Instant resultFromDate = DateConversions.toInstant(javaDate, null);
        assertThat("Instant derived from java.util.Date should match epoch millis",
                resultFromDate, is(expectedFromDate));

        // --------------------------------------------------------------------
        // 2) Fallback to a supplied Converter for a type that DateConversions does
        //    not handle directly (e.g., a String representation of an instant)
        // --------------------------------------------------------------------
        String isoString = "2021-06-01T12:00:00Z";
        Instant expectedFromString = Instant.parse(isoString);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library's Converter contract is typically: <T> T convert(Object from, Class<T> toClass)
        Mockito.when(mockConverter.convert(isoString, Instant.class)).thenReturn(expectedFromString);

        Instant resultFromString = DateConversions.toInstant(isoString, mockConverter);
        assertThat("Instant derived via Converter from ISO‑8601 string should match expected",
                resultFromString, is(expectedFromString));

        // Verify that the mock was actually invoked – this proves the fallback path was used.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, Instant.class);
    }
}
