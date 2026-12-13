package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Year;

public class YearConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Normal conversion – a Year instance should yield its int value.
        Year year = Year.of(1999);
        Converter mockConverter = Mockito.mock(Converter.class);
        int result = YearConversions.toInt(year, mockConverter);
        assertEquals(1999, result);

        // Null source should result in a NullPointerException.
        try {
            YearConversions.toInt(null, mockConverter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException ignored) {
            // Expected exception.
        }

        // Passing an object of the wrong type should cause a ClassCastException.
        try {
            YearConversions.toInt("2020", mockConverter);
            fail("Expected ClassCastException when source is not a Year");
        } catch (ClassCastException ignored) {
            // Expected exception.
        }
    }
}
