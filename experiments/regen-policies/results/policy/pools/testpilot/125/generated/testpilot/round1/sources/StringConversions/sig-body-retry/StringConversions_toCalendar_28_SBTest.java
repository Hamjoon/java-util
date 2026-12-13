package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Calendar;

import static org.junit.Assert.*;

public class StringConversions_toCalendar_28_SBTest {

    @Test
    public void testToCalendar() {
        // Arrange – mock a Converter whose Options return a known ZoneId
        // Use a deep‑stub so we can stub getOptions().getZoneId() without needing the
        // concrete Options class (which is not visible to the test code).
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        ZoneId targetZone = ZoneId.of("Europe/Paris");
        Mockito.when(mockConverter.getOptions().getZoneId()).thenReturn(targetZone);

        // The ZonedDateTime that the static toZonedDateTime method will return
        ZonedDateTime sourceZdt = ZonedDateTime.of(2023, 5, 10,
                12, 30, 0, 0, ZoneId.of("UTC"));

        // Mock the static call to StringConversions.toZonedDateTime(...)
        try (MockedStatic<StringConversions> mocked = Mockito.mockStatic(StringConversions.class)) {
            mocked.when(() -> StringConversions.toZonedDateTime(Mockito.any(), Mockito.any()))
                  .thenReturn(sourceZdt);

            // Act – invoke the method under test
            Calendar result = StringConversions.toCalendar("ignored input", mockConverter);

            // Assert – result must not be null
            assertNotNull("Calendar should not be null", result);

            // The method should convert the source ZonedDateTime to the target zone
            ZonedDateTime expectedZdt = sourceZdt.withZoneSameInstant(targetZone);
            long expectedMillis = expectedZdt.toInstant().toEpochMilli();

            assertEquals("Calendar milliseconds must match converted ZonedDateTime",
                    expectedMillis, result.getTimeInMillis());

            // The Calendar's TimeZone must correspond to the target ZoneId
            assertEquals("Calendar TimeZone must match target ZoneId",
                    targetZone.getId(), result.getTimeZone().getID());

            // Verify that the static helper was called exactly once with the supplied arguments
            mocked.verify(() -> StringConversions.toZonedDateTime("ignored input", mockConverter),
                    Mockito.times(1));
        }
    }
}
