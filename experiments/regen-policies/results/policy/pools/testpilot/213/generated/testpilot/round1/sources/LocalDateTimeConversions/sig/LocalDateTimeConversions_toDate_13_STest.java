package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * Tests for {@link LocalDateTimeConversions#toDate(Object, Converter)}.
 */
public class LocalDateTimeConversions_toDate_13_STest {

    @Test
    public void testToDate() {
        // -----------------------------------------------------------------
        // 1) Direct conversion of a LocalDateTime to java.util.Date
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        // The conversion uses the system default time‑zone (as the library does).
        Date expected = Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());

        // The converter is not needed for a LocalDateTime, but we pass a mock
        // to verify that it is *not* consulted for this case.
        Converter mockConverter = Mockito.mock(Converter.class);
        Date result = LocalDateTimeConversions.toDate(ldt, mockConverter);
        assertEquals("LocalDateTime should be converted to the expected Date", expected, result);
        // Verify that the mock converter was never called.
        Mockito.verifyZeroInteractions(mockConverter);

        // -----------------------------------------------------------------
        // 2) Delegation to the supplied Converter for unsupported types
        // -----------------------------------------------------------------
        Date fallbackDate = new Date(123_456_789L);
        // Configure the mock to return the fallbackDate for any conversion request.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Date.class)))
               .thenReturn(fallbackDate);

        // Pass an object that LocalDateTimeConversions does not handle (e.g., a String).
        Object unsupported = "not a date";
        Date delegatedResult = LocalDateTimeConversions.toDate(unsupported, mockConverter);
        assertSame("Unsupported type should be delegated to the supplied Converter",
                   fallbackDate, delegatedResult);
        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unsupported, Date.class);
    }
}
