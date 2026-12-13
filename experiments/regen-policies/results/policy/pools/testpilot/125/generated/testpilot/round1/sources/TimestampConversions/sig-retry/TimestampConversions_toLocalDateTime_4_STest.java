package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.mockito.Mockito.*;

public class TimestampConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // ------------------------------------------------------------
        // 1. Direct conversion from java.sql.Timestamp – the Converter
        //    should NOT be invoked and the result must equal
        //    Timestamp.toLocalDateTime().
        // ------------------------------------------------------------
        Timestamp ts = Timestamp.valueOf("2022-12-31 23:59:59.123456789");
        Converter mockConverter = mock(Converter.class);

        // Stub getOptions() to avoid NPE inside TimestampConversions
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Provide a non‑null ZoneId (the actual value is irrelevant for this test)
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        LocalDateTime fromTimestamp = TimestampConversions.toLocalDateTime(ts, mockConverter);
        assertThat("Timestamp should be converted directly to LocalDateTime",
                fromTimestamp, is(ts.toLocalDateTime()));
        // verify that the mock converter was never used for a Timestamp
        verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. Indirect conversion – an object that TimestampConversions
        //    does not recognise (e.g., a String) must be delegated to the
        //    supplied Converter.
        // ------------------------------------------------------------
        String dateString = "2023-01-02T15:30:45";
        LocalDateTime expectedLdt = LocalDateTime.of(2023, 1, 2, 15, 30, 45);
        // stub the mock to return the expected value when asked to convert the string
        when(mockConverter.convert(dateString, LocalDateTime.class)).thenReturn(expectedLdt);

        LocalDateTime fromString = TimestampConversions.toLocalDateTime(dateString, mockConverter);
        assertThat("String should be delegated to the Converter", fromString, is(expectedLdt));
        // verify that the converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(dateString, LocalDateTime.class);
    }
}
