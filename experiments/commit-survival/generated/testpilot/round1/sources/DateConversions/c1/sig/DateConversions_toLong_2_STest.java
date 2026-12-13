package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link DateConversions#toLong(Object, Converter)}.
 */
public class DateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // -----------------------------------------------------------------
        // 1. Direct conversion of a java.util.Date – no Converter needed.
        // -----------------------------------------------------------------
        long expectedMillis = 1_622_548_800_000L; // 2021‑06‑01T00:00:00Z
        Date date = new Date(expectedMillis);
        long actualFromDate = DateConversions.toLong(date, null);
        assertThat("Date should be converted to its epoch milliseconds", actualFromDate, is(expectedMillis));

        // -----------------------------------------------------------------
        // 2. Direct conversion of a java.sql.Timestamp – no Converter needed.
        // -----------------------------------------------------------------
        Timestamp ts = new Timestamp(expectedMillis);
        long actualFromTimestamp = DateConversions.toLong(ts, null);
        assertThat("Timestamp should be converted to its epoch milliseconds", actualFromTimestamp, is(expectedMillis));

        // -----------------------------------------------------------------
        // 3. Conversion of an unsupported type – the supplied Converter must be used.
        // -----------------------------------------------------------------
        String isoString = "2021-06-01T00:00:00Z";

        // Mock a Converter that knows how to turn the ISO string into a Long.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(isoString), Mockito.eq(Long.class)))
               .thenReturn(expectedMillis);

        long actualFromString = DateConversions.toLong(isoString, mockConverter);
        assertThat("String should be delegated to the provided Converter", actualFromString, is(expectedMillis));

        // Verify that the mock was indeed called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(isoString), Mockito.eq(Long.class));
    }
}
