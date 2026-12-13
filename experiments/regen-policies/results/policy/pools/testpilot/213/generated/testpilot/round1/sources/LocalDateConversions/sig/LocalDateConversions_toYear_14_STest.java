package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.Year;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link LocalDateConversions#toYear(Object, Converter)}.
 */
public class LocalDateConversions_toYear_14_STest {

    // a type that LocalDateConversions does not handle directly
    private static final class NotHandled { }

    @Test
    public void testToYear() {
        // -----------------------------------------------------------------
        // 1) Direct conversion – a LocalDate should be converted to its Year
        // -----------------------------------------------------------------
        LocalDate date = LocalDate.of(2021, 3, 14);
        // the converter argument is not needed for this path; null is acceptable
        Year fromDate = LocalDateConversions.toYear(date, null);
        assertEquals(Year.of(2021), fromDate);

        // -----------------------------------------------------------------
        // 2) Fallback conversion – an unknown type should be delegated to the
        //    supplied Converter, and the result returned unchanged.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        NotHandled unknown = new NotHandled();
        Year expected = Year.of(1999);

        // configure the mock to return the expected Year when asked to convert
        Mockito.when(mockConverter.convert(unknown, Year.class)).thenReturn(expected);

        Year fromUnknown = LocalDateConversions.toYear(unknown, mockConverter);
        assertEquals(expected, fromUnknown);

        // verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknown, Year.class);
    }
}
