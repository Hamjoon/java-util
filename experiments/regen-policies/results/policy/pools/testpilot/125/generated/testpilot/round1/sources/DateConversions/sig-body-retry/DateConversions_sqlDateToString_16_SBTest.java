package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.ZoneId;
import java.util.Calendar;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DateConversions_sqlDateToString_16_SBTest {

    @Test
    public void testSqlDateToString() {
        // ------------------------------------------------------------
        // Arrange: a known java.sql.Date (mid‑night 2021‑01‑01 UTC)
        // ------------------------------------------------------------
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(0L);               // epoch
        cal.set(2021, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long expectedMillis = cal.getTimeInMillis();
        Date sqlDate = new Date(expectedMillis);

        // ------------------------------------------------------------
        // Mock a Converter that simply returns a fixed string for any
        // Date→String conversion and also returns a non‑null
        // ConverterOptions (required by DateConversions.sqlDateToString)
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // stub getOptions() → non‑null ConverterOptions with a ZoneId
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // stub the actual conversion
        Mockito.when(mockConverter.convert(Mockito.any(java.util.Date.class), Mockito.eq(String.class)))
               .thenReturn("mocked-string");

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);

        // ------------------------------------------------------------
        // Assert the returned string is the one supplied by the mock
        // ------------------------------------------------------------
        assertThat(result, is("mocked-string"));

        // ------------------------------------------------------------
        // Capture the Date argument passed to the converter to verify it
        // matches the sqlDate time
        // ------------------------------------------------------------
        ArgumentCaptor<java.util.Date> dateCaptor = ArgumentCaptor.forClass(java.util.Date.class);
        Mockito.verify(mockConverter).convert(dateCaptor.capture(), Mockito.eq(String.class));
        java.util.Date capturedDate = dateCaptor.getValue();

        assertNotNull("Converter should receive a non‑null Date", capturedDate);
        assertThat("The Date passed to the converter must have the same epoch millis as the sqlDate",
                capturedDate.getTime(), is(expectedMillis));
    }
}
