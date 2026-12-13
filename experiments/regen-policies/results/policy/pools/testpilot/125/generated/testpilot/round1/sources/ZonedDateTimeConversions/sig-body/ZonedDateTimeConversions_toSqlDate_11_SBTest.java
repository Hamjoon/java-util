package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.sql.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class ZonedDateTimeConversions_toSqlDate_11_SBTest {

    @Test
    public void testToSqlDate() {
        // Arrange – a known instant (2021‑06‑01T00:00:00Z) and its epoch‑millis value
        long epochMillis = 1622505600000L; // 2021‑06‑01 00:00:00 UTC
        ZonedDateTime zdt = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(epochMillis), ZoneId.of("UTC"));

        // Mock a Converter that will be asked to convert the ZonedDateTime to a Long
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion contract used inside ZonedDateTimeConversions.toLong is:
        //   converter.convert(from, Long.class)
        Mockito.when(mockConverter.convert(eq(zdt), eq(Long.class))).thenReturn(epochMillis);

        // Act – invoke the method under test
        Date actual = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);

        // Assert – the returned java.sql.Date must wrap the same epoch‑millis value
        Date expected = new Date(epochMillis);
        assertThat(actual, is(expected));

        // Verify that the converter was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(zdt), eq(Long.class));
    }
}
