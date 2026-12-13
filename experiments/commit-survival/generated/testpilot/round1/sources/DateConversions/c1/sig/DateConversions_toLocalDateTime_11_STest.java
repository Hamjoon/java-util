package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalDateTime;

/**
 * Tests for {@link DateConversions#toLocalDateTime(Object, Converter)}.
 */
public class DateConversions_toLocalDateTime_11_STest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: create an object that DateConversions does not recognise
        class Unconvertible {}
        Unconvertible source = new Unconvertible();

        // Expected result that the mock Converter will return
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 12, 34, 56);

        // Mock a Converter that will be used as the fallback conversion mechanism
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(LocalDateTime.class)))
               .thenReturn(expected);

        // Act: invoke the method under test
        LocalDateTime actual = DateConversions.toLocalDateTime(source, mockConverter);

        // Assert: the result should be the value supplied by the mock Converter
        assertEquals("The returned LocalDateTime should match the mock's value", expected, actual);

        // Verify: the mock Converter's convert method was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, LocalDateTime.class);
    }
}
