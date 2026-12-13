package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.YearMonth;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toYearMonth_17_STest {

    @Test
    public void testToYearMonth() {
        // 1️⃣ Direct conversion when the source is already a YearMonth
        YearMonth expectedYm = YearMonth.of(2020, 11);
        YearMonth actualYm = OffsetDateTimeConversions.toYearMonth(expectedYm, null);
        assertEquals("When the source is a YearMonth it should be returned unchanged", expectedYm, actualYm);

        // 2️⃣ Conversion from OffsetDateTime (year‑month should be extracted)
        OffsetDateTime odt = OffsetDateTime.of(2021, 3, 15, 10, 20, 30, 0, ZoneOffset.UTC);
        YearMonth fromOdt = OffsetDateTimeConversions.toYearMonth(odt, null);
        assertEquals("YearMonth extracted from OffsetDateTime is incorrect",
                YearMonth.of(2021, 3), fromOdt);

        // 3️⃣ Fallback to the supplied Converter for an unsupported type
        Object unknown = new Object(); // not a type the conversion method knows about
        Converter mockConverter = Mockito.mock(Converter.class);
        YearMonth fallbackResult = YearMonth.of(1999, 12);
        Mockito.when(mockConverter.convert(unknown, YearMonth.class)).thenReturn(fallbackResult);

        YearMonth fromUnknown = OffsetDateTimeConversions.toYearMonth(unknown, mockConverter);
        assertEquals("Converter fallback did not return the expected YearMonth", fallbackResult, fromUnknown);
        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter).convert(unknown, YearMonth.class);
    }
}
