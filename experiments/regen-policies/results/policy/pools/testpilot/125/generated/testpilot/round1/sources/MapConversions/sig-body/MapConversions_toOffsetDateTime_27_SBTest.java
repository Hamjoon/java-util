package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toOffsetDateTime(Object, Converter)}.
 */
public class MapConversions_toOffsetDateTime_27_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Converter that knows how to convert the
        // supplied raw values into the appropriate java.time types.
        // -----------------------------------------------------------------
        Converter converter = Mockito.mock(Converter.class);

        // ---------- First scenario: TIME + OFFSET, no DATE ----------
        String rawTime1 = "2023-01-01T12:34:56";
        String rawOffset1 = "+02:00";

        LocalDateTime expectedLdt = LocalDateTime.of(2023, 1, 1, 12, 34, 56);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(2);
        OffsetDateTime expectedResult1 = OffsetDateTime.of(expectedLdt, expectedOffset);

        Mockito.when(converter.convert(rawTime1, LocalDateTime.class)).thenReturn(expectedLdt);
        Mockito.when(converter.convert(rawOffset1, ZoneOffset.class)).thenReturn(expectedOffset);

        Map<String, Object> map1 = new CompactMap<>();
        map1.put(MapConversions.TIME, rawTime1);
        map1.put(MapConversions.OFFSET, rawOffset1);
        // DATE is deliberately omitted

        // Act
        OffsetDateTime actual1 = MapConversions.toOffsetDateTime(map1, converter);

        // Assert
        assertEquals("OffsetDateTime should be built from LocalDateTime + ZoneOffset",
                expectedResult1, actual1);

        // ---------- Second scenario: DATE + TIME + OFFSET ----------
        String rawDate2 = "2023-02-03";
        String rawTime2 = "08:15:30";
        String rawOffset2 = "-05:00";

        LocalDate expectedLd = LocalDate.of(2023, 2, 3);
        LocalTime expectedLt = LocalTime.of(8, 15, 30);
        ZoneOffset expectedOffset2 = ZoneOffset.ofHours(-5);
        OffsetDateTime expectedResult2 = OffsetDateTime.of(expectedLd, expectedLt, expectedOffset2);

        Mockito.when(converter.convert(rawDate2, LocalDate.class)).thenReturn(expectedLd);
        Mockito.when(converter.convert(rawTime2, LocalTime.class)).thenReturn(expectedLt);
        Mockito.when(converter.convert(rawOffset2, ZoneOffset.class)).thenReturn(expectedOffset2);

        Map<String, Object> map2 = new CompactMap<>();
        map2.put(MapConversions.DATE, rawDate2);
        map2.put(MapConversions.TIME, rawTime2);
        map2.put(MapConversions.OFFSET, rawOffset2);

        // Act
        OffsetDateTime actual2 = MapConversions.toOffsetDateTime(map2, converter);

        // Assert
        assertEquals("OffsetDateTime should be built from LocalDate + LocalTime + ZoneOffset",
                expectedResult2, actual2);
    }
}
