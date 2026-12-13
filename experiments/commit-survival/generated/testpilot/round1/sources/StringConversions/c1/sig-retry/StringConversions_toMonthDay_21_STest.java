package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.MonthDay;
import java.time.format.DateTimeParseException;

public class StringConversions_toMonthDay_21_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – a mock Converter (the implementation under test does not use it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – conversion from a correctly‑formatted string
        MonthDay fromString = StringConversions.toMonthDay("--12-25", converter);
        assertEquals(MonthDay.of(12, 25), fromString);

        // Act & Assert – passing an existing MonthDay as a string should return an equal instance
        MonthDay original = MonthDay.of(2, 14);
        MonthDay fromMonthDayString = StringConversions.toMonthDay(original.toString(), converter);
        assertEquals(original, fromMonthDayString);

        // Act & Assert – null input should yield null
        assertNull(StringConversions.toMonthDay(null, converter));

        // Act & Assert – an invalid string should cause a DateTimeParseException
        try {
            StringConversions.toMonthDay("invalid-format", converter);
            fail("Expected DateTimeParseException to be thrown for an invalid MonthDay string");
        } catch (DateTimeParseException e) {
            // Expected exception – verify its type explicitly
            assertThat(e, Matchers.instanceOf(DateTimeParseException.class));
        }
    }
}
