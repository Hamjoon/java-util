package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Calendar;

/**
 * Fixed unit test for {@link NumberConversions#toCalendar(Object, Converter)}.
 *
 * The original test failed because {@code NumberConversions.toCalendar} casts the
 * supplied value to {@code Number} before attempting any conversion. Supplying a
 * {@code String} therefore caused a {@code ClassCastException}. The test now
 * supplies a {@code Long} (which is a {@code Number}) and verifies that the
 * resulting {@code Calendar} contains the expected epoch‑millis value.  Since the
 * method short‑circuits for {@code Number} inputs, the mock {@code Converter}
 * should not be invoked; this is asserted with {@code verifyZeroInteractions}.
 */
public class NumberConversions_toCalendar_32_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange: a mock Converter (not expected to be used for Number inputs)
        Converter mockConverter = mock(Converter.class);

        // Use a Long value – a Number – as the input to avoid the ClassCastException
        final long expectedMillis = 1_617_123_456_789L;
        Long dummyInput = expectedMillis;   // autoboxed Long, implements Number

        // Act: invoke the method under test
        Calendar result = NumberConversions.toCalendar(dummyInput, mockConverter);

        // Assert: the result is a Calendar with the expected time in millis
        assertNotNull("Calendar should not be null", result);
        assertEquals("Calendar time should match the input long value",
                     expectedMillis, result.getTimeInMillis());

        // Verify that the converter was never called because the input is already a Number
        verifyZeroInteractions(mockConverter);
    }
}
