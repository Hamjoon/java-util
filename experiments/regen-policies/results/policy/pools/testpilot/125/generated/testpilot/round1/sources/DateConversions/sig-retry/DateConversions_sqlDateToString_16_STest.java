package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Date;
import java.time.ZoneId;

/**
 * Tests for {@link DateConversions#sqlDateToString(Object, Converter)}.
 */
public class DateConversions_sqlDateToString_16_STest {

    @Test
    public void testSqlDateToString() {
        // -------------------------------------------------
        // Arrange – a known java.sql.Date instance
        // -------------------------------------------------
        Date sqlDate = new Date(0L); // 1970‑01‑01 00:00:00 GMT

        // -------------------------------------------------
        // Arrange – a mock Converter that returns a predictable String
        // -------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);

        // DateConversions.sqlDateToString queries the converter's options,
        // so we must stub getOptions() and the ZoneId it returns.
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // The actual conversion that the method under test delegates to.
        Mockito.when(mockConverter.convert(sqlDate, String.class)).thenReturn("1970-01-01");

        // -------------------------------------------------
        // Act – invoke the method under test
        // -------------------------------------------------
        String result = DateConversions.sqlDateToString(sqlDate, mockConverter);

        // -------------------------------------------------
        // Assert – the returned string matches the mock's response
        // -------------------------------------------------
        assertEquals("1970-01-01", result);

        // -------------------------------------------------
        // Verify – the converter was called exactly once with the expected arguments
        // -------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(1)).convert(sqlDate, String.class);
        Mockito.verify(mockConverter, Mockito.times(1)).getOptions();
        Mockito.verify(mockOptions, Mockito.times(1)).getZoneId();

        // -------------------------------------------------
        // Additional sanity check – null input should yield null without invoking the converter
        // -------------------------------------------------
        Converter mockConverterForNull = Mockito.mock(Converter.class);
        // No stubbing needed – the method must not touch this mock at all.
        assertNull(DateConversions.sqlDateToString(null, mockConverterForNull));
        Mockito.verifyNoInteractions(mockConverterForNull);
    }
}
