package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.Year;
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toString(Object, Converter)}.
 */
public class YearConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Year year = Year.of(1999);

        // Act
        String result = YearConversions.toString(year, mockConverter);

        // Assert – normal case
        assertEquals("1999", result);

        // Assert – non‑Year argument should cause a ClassCastException
        try {
            YearConversions.toString("not a Year", mockConverter);
            fail("Expected ClassCastException for non‑Year argument");
        } catch (ClassCastException expected) {
            // expected exception
        }

        // Assert – null argument should cause a NullPointerException
        try {
            YearConversions.toString(null, mockConverter);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
