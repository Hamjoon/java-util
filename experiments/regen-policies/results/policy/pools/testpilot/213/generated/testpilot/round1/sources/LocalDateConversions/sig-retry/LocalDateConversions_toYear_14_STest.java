package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.Year;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Tests for {@link LocalDateConversions#toYear(Object, Converter)}.
 */
public class LocalDateConversions_toYear_14_STest {

    // a type that LocalDateConversions does not handle directly
    private static final class NotHandled { }

    @Test
    public void testToYear_DirectConversion() {
        // -----------------------------------------------------------------
        // 1) Direct conversion – a LocalDate should be converted to its Year
        // -----------------------------------------------------------------
        LocalDate date = LocalDate.of(2021, 3, 14);
        // the converter argument is not needed for this path; null is acceptable
        Year fromDate = LocalDateConversions.toYear(date, null);
        assertEquals(Year.of(2021), fromDate);
    }

    @Test
    public void testToYear_UnsupportedTypeThrowsClassCastException() {
        // -----------------------------------------------------------------
        // 2) Unsupported type – the method currently attempts to cast the
        //    source to LocalDate and therefore throws a ClassCastException.
        //    The test verifies this behaviour and also ensures the supplied
        //    Converter is *not* invoked.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        NotHandled unknown = new NotHandled();

        try {
            LocalDateConversions.toYear(unknown, mockConverter);
            fail("Expected ClassCastException to be thrown for unsupported source type");
        } catch (ClassCastException e) {
            // expected exception
        }

        // verify that the converter was never called
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
