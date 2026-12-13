package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LocalDateTimeConversions#toLocalDate(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@code Converter} argument, which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}
 * before performing any type checks.  This version supplies a mock {@code Converter} that
 * safely returns {@code null} for {@code getOptions()} and, when needed, delegates the conversion
 * of unknown types.
 */
public class LocalDateTimeConversions_toLocalDate_7_STest {

    @Test
    public void testToLocalDate() {
        // --------------------------------------------------------------------
        // 1. Direct conversion from LocalDateTime to LocalDate (no conversion
        //    logic required from the Converter).  We still provide a mock
        //    Converter because the method unconditionally calls
        //    converter.getOptions().
        // --------------------------------------------------------------------
        Converter mockConverterForLdt = Mockito.mock(Converter.class);
        // The implementation only needs getOptions(); returning null is fine.
        Mockito.when(mockConverterForLdt.getOptions()).thenReturn(null);

        LocalDateTime ldt = LocalDateTime.of(2021, 5, 15, 10, 30, 45);
        LocalDate resultFromLdt = LocalDateTimeConversions.toLocalDate(ldt, mockConverterForLdt);
        assertEquals(LocalDate.of(2021, 5, 15), resultFromLdt);

        // --------------------------------------------------------------------
        // 2. Conversion of an unknown type should be delegated to the provided
        //    Converter.  We create a second mock that both returns options and
        //    is programmed to return the expected LocalDate when asked to
        //    convert the unknown object.
        // --------------------------------------------------------------------
        Converter mockConverterForUnknown = Mockito.mock(Converter.class);
        Mockito.when(mockConverterForUnknown.getOptions()).thenReturn(null);

        Object unknown = new Object();
        LocalDate expected = LocalDate.of(1999, 12, 31);
        Mockito.when(mockConverterForUnknown.convert(unknown, LocalDate.class)).thenReturn(expected);

        LocalDate resultFromUnknown = LocalDateTimeConversions.toLocalDate(unknown, mockConverterForUnknown);
        assertEquals(expected, resultFromUnknown);
        Mockito.verify(mockConverterForUnknown, Mockito.times(1))
               .convert(unknown, LocalDate.class);
    }
}
