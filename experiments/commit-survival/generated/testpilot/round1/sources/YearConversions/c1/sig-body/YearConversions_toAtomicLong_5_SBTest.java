package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toAtomicLong(Object, Converter)}.
 */
public class YearConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange: a source object and a mock Converter that pretends to convert it to an int.
        String source = "2023";
        Converter mockConverter = Mockito.mock(Converter.class);
        // The YearConversions implementation ultimately calls converter.convert(source, Integer.class)
        // (or a similar signature). We stub that call to return the expected int value.
        Mockito.when(mockConverter.convert(Mockito.eq(source), Mockito.eq(Integer.class)))
               .thenReturn(2023);

        // Act: invoke the method under test.
        AtomicLong result = YearConversions.toAtomicLong(source, mockConverter);

        // Assert: the AtomicLong should contain the int value supplied by the mock.
        assertEquals(2023L, result.get());
    }
}
