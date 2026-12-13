package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Date;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests the CalendarConversions.toString(Object, Converter) method.
 */
public class CalendarConversions_toString_16_SBTest {

    @Test
    public void testToString() {
        // Arrange: a known calendar instance
        Calendar cal = new GregorianCalendar(2023, Calendar.JANUARY, 15, 10, 30, 45);
        cal.set(Calendar.MILLISECOND, 123);
        Date expectedDate = cal.getTime();

        // Mock the Converter (its behaviour is irrelevant because we stub DateConversions)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Stub the static DateConversions.toString method
        try (MockedStatic<DateConversions> mocked = Mockito.mockStatic(DateConversions.class)) {
            mocked.when(() -> DateConversions.toString(any(Date.class), Mockito.eq(mockConverter)))
                  .thenAnswer(invocation -> {
                      // Verify that the Date passed is exactly the one from the calendar
                      Object argDate = invocation.getArgument(0);
                      assertThat(argDate, instanceOf(Date.class));
                      assertEquals(expectedDate, argDate);
                      // Return a distinctive string so we can assert the result
                      return "formatted-date-string";
                  });

            // Act: invoke the method under test
            String result = CalendarConversions.toString(cal, mockConverter);

            // Assert: the result should be the string returned by the stubbed DateConversions method
            assertEquals("formatted-date-string", result);

            // Verify that DateConversions.toString was called exactly once with the expected arguments
            mocked.verify(() -> DateConversions.toString(expectedDate, mockConverter), Mockito.times(1));
        }
    }
}
