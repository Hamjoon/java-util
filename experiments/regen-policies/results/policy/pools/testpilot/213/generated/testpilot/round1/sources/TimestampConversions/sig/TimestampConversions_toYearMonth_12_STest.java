package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDate;
import java.time.YearMonth;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampConversions#toYearMonth(Object, Converter)}.
 */
public class TimestampConversions_toYearMonth_12_STest {

    @Test
    public void testToYearMonth() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that will be used only for types
        // that TimestampConversions does not handle directly.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth expectedFromString = YearMonth.of(2021, 7);
        Mockito.when(mockConverter.convert("2021-07", YearMonth.class))
               .thenReturn(expectedFromString);

        // ------------------------------------------------------------
        // 1. Direct conversion from a supported type (LocalDate).
        //    The mock Converter must NOT be invoked.
        // ------------------------------------------------------------
        LocalDate localDate = LocalDate.of(2020, 5, 15);
        YearMonth fromLocalDate = TimestampConversions.toYearMonth(localDate, mockConverter);
        assertEquals("LocalDate should be converted to YearMonth", YearMonth.of(2020, 5), fromLocalDate);
        // Verify that the converter was never called for this argument.
        Mockito.verify(mockConverter, Mockito.never())
               .convert(localDate, YearMonth.class);

        // ------------------------------------------------------------
        // 2. Conversion from an unsupported type (String) – should fall back
        //    to the provided Converter.
        // ------------------------------------------------------------
        YearMonth fromString = TimestampConversions.toYearMonth("2021-07", mockConverter);
        assertEquals("String conversion should be delegated to the Converter",
                     expectedFromString, fromString);
        // Verify that the converter was called exactly once with the expected args.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("2021-07", YearMonth.class);
    }
}
