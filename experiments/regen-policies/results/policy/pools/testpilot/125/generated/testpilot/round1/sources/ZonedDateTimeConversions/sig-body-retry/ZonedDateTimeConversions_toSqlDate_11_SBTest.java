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

        // Mock a Converter that will be asked to convert the ZonedDateTime to a java.util.Date
        Converter mockConverter = Mockito.mock(Converter.class);
        // The actual implementation of ZonedDateTimeConversions.toSqlDate calls
        //   converter.convert(zdt, java.util.Date.class)
        // and then creates a java.sql.Date from the resulting java.util.Date.
        Mockito.when(mockConverter.convert(eq(zdt), eq(java.util.Date.class)))
               .thenReturn(new java.util.Date(epochMillis));

        // Act – invoke the method under test
        Date actual = ZonedDateTimeConversions.toSqlDate(zdt, mockConverter);

        // Assert – the returned java.sql.Date must wrap the same epoch‑millis value
        Date expected = new Date(epochMillis);
        assertThat(actual, is(expected));

        // Verify that the converter was indeed called once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(zdt), eq(java.util.Date.class));
    }
}
