package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Calendar;

/**
 * Fixed test for {@link NumberConversions#toCalendar(Object, Converter)}.
 *
 * The original test passed a plain {@code Object} as the value to be converted.
 * {@code NumberConversions.toCalendar} attempts to cast the supplied value to
 * {@code Number} before delegating to the {@code Converter}.  Supplying a raw
 * {@code Object} therefore caused a {@code ClassCastException}.  The test now
 * supplies a {@code Long} (which implements {@code Number}) so the method can
 * obtain the epoch milliseconds directly.  The mock {@code Converter} is still
 * provided to verify that it is *not* used when the value is already a
 * {@code Number}.
 */
public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a known epoch millisecond value wrapped in a Long (Number)
        final long expectedMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Long input = expectedMillis;               // implements Number

        // A mock Converter is supplied but should never be invoked
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        Calendar result = NumberConversions.toCalendar(input, mockConverter);

        // Assert: the Calendar is not null and contains the expected time
        assertNotNull("Resulting Calendar should not be null", result);
        assertEquals("Calendar should contain the expected epoch milliseconds",
                     expectedMillis, result.getTimeInMillis());

        // Verify that the mock Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
