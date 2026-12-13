package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import org.junit.Test;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.time.LocalDate;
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

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // CalendarConversions.toLocalDate ultimately calls converter.convert(..., ZonedDateTime.class)
        Mockito.when(mockConverter.convert(any(), eq(ZonedDateTime.class))).thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDate actualDate = CalendarConversions.toLocalDate("irrelevant input", mockConverter);

        // Assert: the returned LocalDate matches the one derived from the stubbed ZonedDateTime
        assertThat(actualDate, is(expectedDate));

        // Verify that the converter was asked to convert the original object to ZonedDateTime
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq("irrelevant input"), eq(ZonedDateTime.class));
    }
}
