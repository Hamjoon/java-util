package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toInt(Object, Converter)}.
 */
public class YearConversions_toInt_3_SBTest {

    @Test
    public void testToInt() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);
        Year year = Year.of(1999);

        // Act
        int result = YearConversions.toInt(year, converter);

        // Assert normal conversion
        assertEquals(1999, result);

        // Assert that a null source throws NPE
        try {
            YearConversions.toInt(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Assert that a non‑Year source throws ClassCastException
        try {
            YearConversions.toInt("2020", converter);
            fail("Expected ClassCastException when source is not a Year");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
