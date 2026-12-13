package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class YearConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Year year = Year.of(2021);

        // Act & Assert – normal case
        String result = YearConversions.toString(year, mockConverter);
        assertEquals("2021", result);

        // Act & Assert – null input should throw NullPointerException
        try {
            YearConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Act & Assert – non‑Year input should throw ClassCastException
        try {
            YearConversions.toString(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException when 'from' is not a Year");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
