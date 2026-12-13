package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link MapConversions#toLocalDateTime(Object, Converter)}.
 */
public class MapConversions_toLocalDateTime_28_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – create a mock Converter that will return a known LocalDateTime
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "2021-05-04T12:30:00";
        LocalDateTime expected = LocalDateTime.of(2021, 5, 4, 12, 30, 0);

        // The Converter API provides a generic `convert` method, not `convertIfNecessary`.
        Mockito.when(mockConverter.convert(
                Mockito.eq(source),
                Mockito.eq(LocalDateTime.class)))
                .thenReturn(expected);

        // Act – invoke the method under test
        LocalDateTime actual = MapConversions.toLocalDateTime(source, mockConverter);

        // Assert – the result should be the exact instance supplied by the mock
        assertSame("The returned LocalDateTime should be the one provided by the Converter",
                expected, actual);

        // Verify – the Converter was asked exactly once to perform the conversion
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(source, LocalDateTime.class);
    }
}
