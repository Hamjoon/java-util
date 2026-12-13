package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Tests for {@link LocalDateConversions#toYearMonth(Object, Converter)}.
 */
public class LocalDateConversions_toYearMonth_15_SBTest {

    @Test
    public void testToYearMonth() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDate validDate = LocalDate.of(2023, 5, 17);

        // Act & Assert – normal conversion
        YearMonth result = LocalDateConversions.toYearMonth(validDate, mockConverter);
        assertEquals(YearMonth.of(2023, 5), result);

        // Act & Assert – null input should throw NPE
        try {
            LocalDateConversions.toYearMonth(null, mockConverter);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Act & Assert – wrong type should throw ClassCastException
        try {
            LocalDateConversions.toYearMonth("2023-05-17", mockConverter);
            fail("Expected ClassCastException for non‑LocalDate input");
        } catch (ClassCastException expected) {
            // expected exception
        }
    }
}
