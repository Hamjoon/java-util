package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.GregorianCalendar;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

public class CalendarConversions_toLocalDate_13_SBTest {

    @Test
    public void testToLocalDate() {
        // Arrange: a known ZonedDateTime and a mock Converter that returns it
        ZonedDateTime expectedZdt = ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
        LocalDate expectedDate = expectedZdt.toLocalDate();

        // Create a Calendar that represents the same instant as expectedZdt
        Calendar calendar = GregorianCalendar.from(expectedZdt);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // CalendarConversions.toLocalDate ultimately calls converter.convert(..., ZonedDateTime.class)
        Mockito.when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(expectedZdt);

        // Act: invoke the method under test with a Calendar (not a String)
        LocalDate actualDate = CalendarConversions.toLocalDate(calendar, mockConverter);

        // Assert: the returned LocalDate matches the one derived from the stubbed ZonedDateTime
        assertThat(actualDate, is(expectedDate));

        // Verify that the converter was asked to convert the original Calendar to ZonedDateTime
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq(calendar), eq(ZonedDateTime.class));
    }
}
