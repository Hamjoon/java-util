package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.sql.Date;

/**
 * Tests for {@link DateConversions#sqlDateToString(Object, Converter)}.
 */
public class DateConversions_sqlDateToString_16_STest {

    @Test
    public void testSqlDateToString() {
        // Arrange: create a known java.sql.Date (e.g., 2023‑01‑01)
        long epochMillis = 1672531200000L; // 2023-01-01 00:00:00 UTC
        Date sqlDate = new Date(epochMillis);

        // Mock a Converter that will be used by the method under test
        @SuppressWarnings("unchecked")
        Converter<Object, Object> mockConverter = Mockito.mock(Converter.class);

        // The method under test accesses converter.getOptions().getZoneId(),
        // so we must provide a non‑null ConverterOptions instance.
        ConverterOptions options = new ConverterOptions(); // defaults are fine for the test
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // Define the behaviour: when asked to convert the sqlDate to String, return a fixed value
        Mockito.when(mockConverter.convert(sqlDate, String.class)).thenReturn("2023-01-01");

        // Act: invoke the static method
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);

        // Assert: the result should be the string supplied by the mock
        assertThat(result, is("2023-01-01"));

        // Verify that the converter was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sqlDate, String.class);
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
