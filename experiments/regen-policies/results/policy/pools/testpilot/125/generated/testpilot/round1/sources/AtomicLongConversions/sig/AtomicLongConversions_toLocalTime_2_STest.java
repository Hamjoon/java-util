package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicLongConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class AtomicLongConversions_toLocalTime_2_STest {

    @Test
    public void testToLocalTime() {
        // Arrange: a source value that is NOT an AtomicLong, so the method should delegate to the Converter
        Long source = 123L;
        LocalTime expected = LocalTime.of(1, 2, 3);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(source, LocalTime.class)).thenReturn(expected);

        // Act: invoke the conversion method
        LocalTime result = AtomicLongConversions.toLocalTime(source, mockConverter);

        // Assert: the result should be exactly what the mock Converter returned
        assertEquals("The conversion should delegate to the provided Converter and return its result",
                     expected, result);

        // Verify: the Converter's convert method was called with the correct arguments
        Mockito.verify(mockConverter).convert(source, LocalTime.class);
    }
}
