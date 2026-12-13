package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Year;
import com.cedarsoftware.util.convert.Converter;

public class YearConversions_toString_11_SBUTest {

    @Test
    public void testToString() {
        // Arrange
        Year year2023 = Year.of(2023);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        String result = YearConversions.toString(year2023, mockConverter);

        // Assert – normal conversion
        assertEquals("2023", result);
        // The converter should not be used; verify no interactions
        Mockito.verifyZeroInteractions(mockConverter);

        // Assert – null input should throw NullPointerException
        try {
            YearConversions.toString(null, mockConverter);
            fail("Expected NullPointerException when 'from' is null");
        } catch (NullPointerException e) {
            // expected
        }

        // Assert – passing an object of wrong type should throw ClassCastException
        try {
            YearConversions.toString("not a year", mockConverter);
            fail("Expected ClassCastException when 'from' is not a Year");
        } catch (ClassCastException e) {
            // expected
        }
    }
}
