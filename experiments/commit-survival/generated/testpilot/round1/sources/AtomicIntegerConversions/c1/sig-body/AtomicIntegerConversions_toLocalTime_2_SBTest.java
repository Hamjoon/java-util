package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicIntegerConversions;
import com.cedarsoftware.util.convert.LongConversions;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import static org.mockito.Mockito.*;

public class AtomicIntegerConversions_toLocalTime_2_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange: create an AtomicInteger and a mock Converter
        AtomicInteger atomic = new AtomicInteger(12345);
        Converter converter = mock(Converter.class);

        // The LocalTime we expect LongConversions.toLocalTime to return
        LocalTime expected = LocalTime.of(12, 34);

        // Mock the static LongConversions.toLocalTime method
        try (MockedStatic<LongConversions> mocked = mockStatic(LongConversions.class)) {
            mocked.when(() -> LongConversions.toLocalTime(12345L, converter))
                  .thenReturn(expected);

            // Act: invoke the method under test
            LocalTime result = AtomicIntegerConversions.toLocalTime(atomic, converter);

            // Assert: the result should be the stubbed LocalTime
            assertEquals("The returned LocalTime should match the stubbed value", expected, result);

            // Verify that LongConversions.toLocalTime was called exactly once with the correct arguments
            mocked.verify(() -> LongConversions.toLocalTime(12345L, converter), times(1));
        }
    }
}
