package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import java.util.concurrent.atomic.AtomicLong;
import org.mockito.Mockito;

public class YearConversions_toAtomicLong_5_SBTest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a mock Converter that should never be consulted for the supported types
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – Integer input
        AtomicLong fromInt = YearConversions.toAtomicLong(Integer.valueOf(2020), mockConverter);
        assertEquals(2020L, fromInt.get());

        // Act & Assert – String input
        AtomicLong fromString = YearConversions.toAtomicLong("2021", mockConverter);
        assertEquals(2021L, fromString.get());

        // Act & Assert – java.time.Year input
        Year year = Year.of(2022);
        AtomicLong fromYear = YearConversions.toAtomicLong(year, mockConverter);
        assertEquals(2022L, fromYear.get());

        // Verify that the mock Converter was never invoked for the above supported conversions
        Mockito.verifyNoInteractions(mockConverter);
    }
}
