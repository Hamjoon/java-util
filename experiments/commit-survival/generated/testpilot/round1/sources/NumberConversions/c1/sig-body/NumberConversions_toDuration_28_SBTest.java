package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import java.time.Duration;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toDuration(Object, Converter)}.
 */
public class NumberConversions_toDuration_28_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – create a mock Converter that always returns the same long value
        Converter mockConverter = Mockito.mock(Converter.class);
        long expectedMillis = 456L;
        Mockito.when(mockConverter.convert(Mockito.eq(Long.class), Mockito.any()))
               .thenReturn(expectedMillis);

        // Act – invoke the method under test
        Duration result = NumberConversions.toDuration("any input", mockConverter);

        // Assert – the result must be a Duration built from the mocked long value
        assertEquals(Duration.ofMillis(expectedMillis), result);

        // Verify – the converter was asked to convert to Long exactly once
        Mockito.verify(mockConverter).convert(Mockito.eq(Long.class), Mockito.any());
    }
}
