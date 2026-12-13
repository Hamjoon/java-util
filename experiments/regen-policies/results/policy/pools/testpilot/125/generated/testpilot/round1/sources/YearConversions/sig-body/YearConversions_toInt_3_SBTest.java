package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;

public class YearConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Normal case: a valid Year instance should return its int value
        Year year2023 = Year.of(2023);
        int result = YearConversions.toInt(year2023, null);
        assertEquals("Year value should be converted to its int representation", 2023, result);

        // Converter argument is ignored – passing a mock should not affect the outcome
        Converter mockConverter = Mockito.mock(Converter.class);
        int resultWithMock = YearConversions.toInt(year2023, mockConverter);
        assertEquals("Converter argument should be ignored", 2023, resultWithMock);

        // Null 'from' argument should throw NullPointerException (cast succeeds, then .getValue() NPE)
        try {
            YearConversions.toInt(null, null);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException e) {
            // expected
        }

        // Passing an object that is not a Year should throw ClassCastException
        try {
            YearConversions.toInt(Integer.valueOf(5), null);
            fail("Expected ClassCastException when 'from' is not a Year");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
