package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LocalDateTimeConversions#toAtomicLong(Object, Converter)}.
 */
public class LocalDateTimeConversions_toAtomicLong_9_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: create a mock Converter that knows how to convert a LocalDateTime to Long
        Converter mockConverter = Mockito.mock(Converter.class);
        LocalDateTime source = LocalDateTime.of(2020, 1, 1, 12, 34, 56);
        Long expectedLong = 12345L;
        Mockito.when(mockConverter.convert(source, Long.class)).thenReturn(expectedLong);

        // Act: invoke the method under test
        AtomicLong result = LocalDateTimeConversions.toAtomicLong(source, mockConverter);

        // Assert: the AtomicLong contains the expected value
        assertNotNull("Resulting AtomicLong should not be null", result);
        assertEquals("AtomicLong should contain the converted long value",
                expectedLong.longValue(), result.get());

        // Verify that the converter was used exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Long.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
