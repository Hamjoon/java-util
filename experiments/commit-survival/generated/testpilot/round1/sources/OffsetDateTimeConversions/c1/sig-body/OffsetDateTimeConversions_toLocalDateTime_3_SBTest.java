package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_3_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: create a known ZonedDateTime and mock a Converter that returns it.
        ZonedDateTime expectedZdt = ZonedDateTime.of(
                2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();

        // Mock the Converter interface. The real Converter has a method:
        // <T> T convert(Object from, Class<T> to);
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedZdt);

        // Act: invoke the method under test with an arbitrary input (the value is ignored by the mock).
        Object dummyInput = new CompactLinkedMap(); // any object works
        LocalDateTime actual = OffsetDateTimeConversions.toLocalDateTime(dummyInput, mockConverter);

        // Assert: the result should be the LocalDateTime part of the mocked ZonedDateTime.
        assertNotNull("Result should not be null", actual);
        assertThat(actual, is(equalTo(expectedLdt)));

        // Verify that the converter was called exactly once with the correct target type.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(dummyInput, ZonedDateTime.class);
    }
}
