package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalDateConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a LocalDate that will be converted via the mock Converter
        LocalDate date = LocalDate.of(2020, 1, 1);
        Converter mockConverter = Mockito.mock(Converter.class);
        // The conversion contract: LocalDate -> Long (epoch day, for example)
        Mockito.when(mockConverter.convert(date, Long.class)).thenReturn(123L);

        // Act – convert the LocalDate
        AtomicLong fromDate = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert – the result should be a new AtomicLong wrapping the mocked Long value
        assertNotNull("Result should not be null", fromDate);
        assertEquals("AtomicLong should contain the value supplied by the mock converter", 123L, fromDate.get());

        // Act – pass an AtomicLong directly (should be returned unchanged)
        AtomicLong original = new AtomicLong(456L);
        AtomicLong fromAtomic = LocalDateConversions.toAtomicLong(original, mockConverter);

        // Assert – the same instance should be returned
        assertSame("When the source is already an AtomicLong the same instance must be returned", original, fromAtomic);

        // Act – pass a null source
        AtomicLong fromNull = LocalDateConversions.toAtomicLong(null, mockConverter);

        // Assert – null input yields null output
        assertNull("Null source should result in null", fromNull);
    }
}
