package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.SimpleTimeZone;

@ExtendWith(MockitoExtension.class)
class TimeZoneConversions_toString_Test {

    /**
     * A mock {@link Converter} that can be reused across tests.
     */
    private Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock before each test to avoid cross‑test interference.
        mockConverter = mock(Converter.class);
    }

    @Test
    void toString_returnsTimeZoneId_forStandardZone() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // WHEN
        String result = TimeZoneConversions.toString(tz, mockConverter);
        // THEN
        assertEquals("UTC", result, "The returned ID should match the TimeZone ID");
        // Verify that the converter was not used.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsTimeZoneId_forCustomZone() {
        // GIVEN
        // A custom ID – TimeZone accepts any string; it will resolve to GMT if unknown.
        String customId = "GMT+02:00";
        TimeZone tz = TimeZone.getTimeZone(customId);
        // WHEN
        String result = TimeZoneConversions.toString(tz, mockConverter);
        // THEN
        assertEquals(customId, result, "The method should return the exact ID supplied to the TimeZone");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_throwsNullPointerException_whenFromIsNull() {
        // GIVEN
        // from is null; the implementation casts to TimeZone and then calls getID(),
        // which will throw NPE.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> TimeZoneConversions.toString(null, mockConverter), "Calling toString with a null source should throw NPE");
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_ignoresConverter_argument() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // WHEN
        String result = TimeZoneConversions.toString(tz, mockConverter);
        // THEN
        assertEquals("America/New_York", result);
        // Ensure the method never called any method on the converter.
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsTimeZoneId_forStandardUTC_withNullConverter() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertEquals("UTC", result, "UTC TimeZone should return its ID");
    }

    @Test
    void toString_returnsTimeZoneId_forStandardUTC_withMockConverter() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("UTC");
        // WHEN
        String result = TimeZoneConversions.toString(tz, mockConverter);
        // THEN
        assertEquals("UTC", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsTimeZoneId_forCustomSubclass() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                return "CustomID";
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            // Required for newer JDKs
            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertEquals("CustomID", result);
    }

    @Test
    void toString_returnsTimeZoneId_forAmericaNewYork_usingMockConverter() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // WHEN
        String result = TimeZoneConversions.toString(tz, mockConverter);
        // THEN
        assertEquals("America/New_York", result);
        verifyNoInteractions(mockConverter);
    }

    @Test
    void toString_returnsTimeZoneId_forGMTPlus02() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertEquals("GMT+02:00", result);
    }

    @Test
    void toString_returnsGMT_whenInvalidZoneIdProvided() {
        // GIVEN
        // falls back to GMT
        TimeZone tz = TimeZone.getTimeZone("Invalid/Zone");
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertEquals("GMT", result);
    }

    @Test
    void toString_returnsCustomSTZId_fromSimpleTimeZone() {
        // GIVEN
        SimpleTimeZone stz = new SimpleTimeZone(3 * 60 * 60 * 1000, "CustomSTZ");
        // WHEN
        String result = TimeZoneConversions.toString(stz, null);
        // THEN
        assertEquals("CustomSTZ", result);
    }

    @Test
    void toString_returnsEmptyString_whenTimeZoneIdIsEmpty() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                return "";
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertEquals("", result);
    }

    @Test
    void toString_returnsWhitespace_whenTimeZoneIdIsWhitespace() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                return "   ";
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertEquals("   ", result);
    }

    @Test
    void toString_propagatesNullId_fromCustomTimeZone() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                return null;
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN
        String result = TimeZoneConversions.toString(tz, null);
        // THEN
        assertNull(result, "A TimeZone whose getID() returns null should cause toString() to return null");
    }

    @Test
    void toString_throwsClassCastException_whenFromIsNotTimeZone() {
        // GIVEN a String instead of a TimeZone
        String notATimeZone = "GMT";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> TimeZoneConversions.toString(notATimeZone, null), "Casting a non‑TimeZone should result in ClassCastException");
    }

    @Test
    void toString_propagatesException_fromCustomTimeZone_getID_IllegalStateException() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                throw new IllegalStateException("bad");
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> TimeZoneConversions.toString(tz, null));
        assertEquals("bad", ex.getMessage());
    }

    @Test
    void toString_propagatesException_fromCustomTimeZone_getID_IllegalArgumentException() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                throw new IllegalArgumentException("bad arg");
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> TimeZoneConversions.toString(tz, null));
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void toString_propagatesException_fromCustomTimeZone_getID_NullPointerException() {
        // GIVEN
        TimeZone tz = new TimeZone() {

            @Override
            public String getID() {
                throw new NullPointerException("null id");
            }

            @Override
            public void setRawOffset(int offset) {
            }

            @Override
            public int getRawOffset() {
                return 0;
            }

            @Override
            public boolean useDaylightTime() {
                return false;
            }

            @Override
            public boolean inDaylightTime(java.util.Date date) {
                return false;
            }

            @Override
            public int getDSTSavings() {
                return 0;
            }

            @Override
            public int getOffset(long date) {
                return 0;
            }

            @Override
            public int getOffset(int era, int year, int month, int day, int dayOfWeek, int milliseconds) {
                return 0;
            }
        };
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> TimeZoneConversions.toString(tz, null));
        assertEquals("null id", ex.getMessage());
    }

    @Test
    void toString_ignoresConverter_argument_whenMockProvided() {
        // GIVEN
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        // WHEN
        String result = TimeZoneConversions.toString(tz, mockConverter);
        // THEN
        assertEquals("America/New_York", result);
        verifyNoInteractions(mockConverter);
    }
}
