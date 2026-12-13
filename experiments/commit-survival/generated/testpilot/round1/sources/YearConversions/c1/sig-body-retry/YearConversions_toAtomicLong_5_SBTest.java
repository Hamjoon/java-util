package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link YearConversions#toAtomicLong(Object, Converter)}.
 */
public class YearConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a Year instance and a mock Converter.
        // The YearConversions implementation will recognise a Year and extract its value,
        // so the mock will never be invoked – we still provide it to satisfy the method signature.
        Year source = Year.of(2023);
        Converter mockConverter = mock(Converter.class);

        // Act: invoke the method under test.
        AtomicLong result = YearConversions.toAtomicLong(source, mockConverter);

        // Assert: the AtomicLong should contain the year value.
        assertEquals(2023L, result.get());
    }
}
