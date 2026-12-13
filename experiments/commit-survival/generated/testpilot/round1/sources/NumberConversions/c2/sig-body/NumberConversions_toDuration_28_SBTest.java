package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Duration;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class NumberConversions_toDuration_28_SBTest {

    @Test
    public void testToDuration() {
        // Arrange: create a mock Converter that will be used by NumberConversions
        @SuppressWarnings("unchecked")
        Converter<Long> mockConverter = (Converter<Long>) Mockito.mock(Converter.class);
        // Define the behavior: when converting the string "12345" to Long, return 12345L
        when(mockConverter.convert("12345", Long.class)).thenReturn(12345L);

        // Act: invoke the method under test
        Duration result = NumberConversions.toDuration("12345", mockConverter);

        // Assert: the Duration should represent 12345 milliseconds
        assertEquals(Duration.ofMillis(12345L), result);

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert("12345", Long.class);
        verifyNoMoreInteractions(mockConverter);
    }
}
