package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.YearConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.Year;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link YearConversions#toShort(Object, Converter)}.
 *
 * The original test used {@code Integer} values directly, which caused a
 * {@code ClassCastException} because {@code YearConversions.toShort} expects a
 * {@code java.time.Year} (or something that can be converted to it).  The test
 * has been rewritten to supply {@code Year} instances (or values that can be
 * converted to a {@code Year}) and to mock the {@link Converter} accordingly.
 */
public class YearConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // 1. Direct Year conversion – no Converter needed.
        short fromYear = YearConversions.toShort(Year.of(2022), null);
        assertEquals((short) 2022, fromYear);

        // 2. String that can be parsed as a year – no Converter needed.
        short fromString = YearConversions.toShort("1999", null);
        assertEquals((short) 1999, fromString);

        // 3. Null input should be treated as 0 (the implementation of toInt does this).
        short fromNull = YearConversions.toShort(null, null);
        assertEquals((short) 0, fromNull);

        // 4. Non‑numeric object – the supplied Converter must be invoked.
        Object custom = new Object();
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // The YearConversions implementation ultimately asks the Converter for a Year.
        Mockito.when(mockConverter.convert(custom, Year.class)).thenReturn(Year.of(1980));

        short fromCustom = YearConversions.toShort(custom, mockConverter);
        assertEquals((short) 1980, fromCustom);

        // Verify that the mock was actually called with the expected arguments.
        Mockito.verify(mockConverter).convert(custom, Year.class);
    }
}
