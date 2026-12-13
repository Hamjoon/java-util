package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class YearConversions_toAtomicLong_5_STest {

    @Test
    public void testToAtomicLong() {
        // Integer input
        AtomicLong fromInt = YearConversions.toAtomicLong(2023, null);
        assertNotNull("Conversion from Integer should not be null", fromInt);
        assertEquals("Integer conversion failed", 2023L, fromInt.get());

        // String input
        AtomicLong fromString = YearConversions.toAtomicLong("1999", null);
        assertNotNull("Conversion from String should not be null", fromString);
        assertEquals("String conversion failed", 1999L, fromString.get());

        // java.time.Year input
        Year yearObj = Year.of(2005);
        AtomicLong fromYear = YearConversions.toAtomicLong(yearObj, null);
        assertNotNull("Conversion from java.time.Year should not be null", fromYear);
        assertEquals("Year conversion failed", 2005L, fromYear.get());

        // Null input should return null (no exception)
        assertNull("Conversion of null should return null", YearConversions.toAtomicLong(null, null));

        // Verify that a mock Converter is not required for these simple cases
        Converter mockConverter = org.mockito.Mockito.mock(Converter.class);
        AtomicLong fromMock = YearConversions.toAtomicLong(2021, mockConverter);
        assertNotNull("Conversion with mock Converter should not be null", fromMock);
        assertEquals("Conversion with mock Converter failed", 2021L, fromMock.get());
    }
}
