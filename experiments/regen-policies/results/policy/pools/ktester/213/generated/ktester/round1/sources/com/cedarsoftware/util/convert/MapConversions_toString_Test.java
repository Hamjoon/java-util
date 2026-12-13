import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URL;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toString_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
//     private Converter converter;

    /**
     * The {@link Converter} used for the majority of test cases (real implementation).
     */
//     private Converter realConverter;

    class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

//     class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

//     class BadToString {

        @Override
        public String toString() {
            throw new RuntimeException("bad toString");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Converter requires a {@link ConverterOptions} instance; the default constructor
        // provides a fully functional converter with the standard built‑in conversions.
//         converter = new Converter(new ConverterOptions());
//         realConverter = new Converter(new ConverterOptions());
    }

//     @Test
//     void toString_usesValueKey_whenPresent() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // integer value
//         map.put("value", 12345);
//         // other entries should be ignored
//         map.put("extra", "ignored");
//         // WHEN
//         String result = MapConversions.toString(map, converter);
//         // THEN
//         assertEquals("12345", result, "MapConversions.toString should extract the 'value' key and convert it to a String");
//     }

//     @Test
//     void toString_usesVKey_whenValueKeyMissing() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // boolean value
//         map.put("_v", true);
//         // should be ignored because "_v" is checked after "value"
//         map.put("value", "should be ignored");
//         // WHEN
//         String result = MapConversions.toString(map, converter);
//         // THEN
//         assertEquals("true", result, "MapConversions.toString should fall back to the '_v' key when 'value' is absent");
//     }

//     @Test
//     void toString_returnsOriginalString_whenSourceIsNotMap() {
//         // GIVEN
//         String source = "plain string";
//         // WHEN
//         String result = MapConversions.toString(source, converter);
//         // THEN
//         assertSame(source, result, "When the source object is not a Map, toString should simply convert the object to a String – for a String this is the same instance");
//     }

//     @Test
//     void toString_returnsNull_whenMapHasNoRecognisedKeys() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         map.put("unknown", 999);
//         // WHEN
//         String result = MapConversions.toString(map, converter);
//         // THEN
//         assertNull(result, "If neither 'value' nor '_v' keys are present, the conversion should yield null");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_nullInput_returnsNull() {
//         String result = MapConversions.toString(null, realConverter);
//         assertNull(result, "When the source object is null the method should return null");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_alreadyString_returnsSameInstance() {
//         String source = "already a string";
//         String result = MapConversions.toString(source, realConverter);
//         assertSame(source, result, "If the input is already a String the method should return it unchanged");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapWithValueKey_convertsValue() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", 123);
//         String result = MapConversions.toString(map, realConverter);
//         assertEquals("123", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapWithVKey_convertsValue() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("_v", true);
//         String result = MapConversions.toString(map, realConverter);
//         assertEquals("true", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapWithBothKeys_prefersValue() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", "first");
//         map.put("_v", "second");
//         String result = MapConversions.toString(map, realConverter);
//         assertEquals("first", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapWithoutValueKeys_fallbackToMapToString() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("foo", "bar");
//         String result = MapConversions.toString(map, realConverter);
//         assertEquals("{foo=bar}", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_throwableWithMessageAndCause_formatsCorrectly() {
//         RuntimeException ex = new RuntimeException("top", new IllegalArgumentException("root"));
//         String result = MapConversions.toString(ex, realConverter);
//         assertEquals("RuntimeException: top; cause=IllegalArgumentException: root", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_throwableWithoutMessage_returnsClassNameOnly() {
//         NullPointerException ex = new NullPointerException();
//         String result = MapConversions.toString(ex, realConverter);
//         assertEquals("NullPointerException", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_localDate_convertsToIso() {
//         LocalDate date = LocalDate.of(2023, 5, 17);
//         String result = MapConversions.toString(date, realConverter);
//         assertEquals("2023-05-17", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_instant_convertsToIso() {
//         Instant instant = Instant.parse("2023-05-17T12:34:56Z");
//         String result = MapConversions.toString(instant, realConverter);
//         assertEquals("2023-05-17T12:34:56Z", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_integerWrapper_converts() {
//         Integer i = Integer.valueOf(42);
//         assertEquals("42", MapConversions.toString(i, realConverter));
//     }

//     @Test
//     void toString_booleanWrapper_converts() {
//         Boolean b = Boolean.TRUE;
//         assertEquals("true", MapConversions.toString(b, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_unknownObject_usesConverter() {
//         Object obj = new Object() {
// 
//             @Override
//             public String toString() {
//                 return "custom";
//             }
//         };
//         String result = MapConversions.toString(obj, realConverter);
//         assertEquals("custom", result);
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_converterThrows_propagatesException() {
//         Converter throwingConverter = mock(Converter.class);
//         when(throwingConverter.convert(any(), eq(String.class))).thenThrow(new ConversionException("boom"));
//         Object src = new Object();
//         assertThrows(ConversionException.class, () -> MapConversions.toString(src, throwingConverter), "If the supplied Converter throws an exception, toString should propagate it");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_localDateTime_convertsToIso() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 15, 30, 45);
//         assertEquals("2023-05-17T15:30:45", MapConversions.toString(ldt, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_localTime_convertsToIso() {
//         LocalTime lt = LocalTime.of(15, 30, 45);
//         assertEquals("15:30:45", MapConversions.toString(lt, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_offsetTime_includesOffset() {
//         OffsetTime ot = OffsetTime.of(15, 30, 45, 0, ZoneOffset.ofHours(2));
//         assertEquals("15:30:45+02:00", MapConversions.toString(ot, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_offsetDateTime_includesOffset() {
//         OffsetDateTime odt = OffsetDateTime.of(2023, 5, 17, 15, 30, 45, 0, ZoneOffset.ofHours(-5));
//         assertEquals("2023-05-17T15:30:45-05:00", MapConversions.toString(odt, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_zonedDateTime_includesZone() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 17, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
//         assertEquals("2023-05-17T15:30:45+02:00[Europe/Paris]", MapConversions.toString(zdt, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_yearMonth_converts() {
//         YearMonth ym = YearMonth.of(2023, 5);
//         assertEquals("2023-05", MapConversions.toString(ym, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_year_converts() {
//         Year y = Year.of(2023);
//         assertEquals("2023", MapConversions.toString(y, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_monthDay_converts() {
//         MonthDay md = MonthDay.of(5, 17);
//         assertEquals("--05-17", MapConversions.toString(md, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_period_converts() {
//         Period p = Period.of(1, 2, 3);
//         assertEquals("P1Y2M3D", MapConversions.toString(p, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_duration_converts() {
//         Duration d = Duration.ofHours(5).plusMinutes(30);
//         assertEquals("PT5H30M", MapConversions.toString(d, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_locale_converts() {
//         Locale locale = Locale.US;
//         assertEquals("en_US", MapConversions.toString(locale, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_currency_converts() {
//         Currency cur = Currency.getInstance("USD");
//         assertEquals("USD", MapConversions.toString(cur, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_uuid_converts() {
//         UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426614174000");
//         assertEquals("123e4567-e89b-12d3-a456-426614174000", MapConversions.toString(uuid, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_uri_converts() {
//         URI uri = URI.create("https://example.com/path?query=1");
//         assertEquals("https://example.com/path?query=1", MapConversions.toString(uri, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_url_converts() throws Exception {
//         URL url = new URL("https://example.com");
//         assertEquals("https://example.com", MapConversions.toString(url, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_atomicBoolean_converts() {
//         assertEquals("true", MapConversions.toString(new AtomicBoolean(true), realConverter));
//     }

//     @Test
//     void toString_atomicInteger_converts() {
//         assertEquals("7", MapConversions.toString(new AtomicInteger(7), realConverter));
//     }

//     @Test
//     void toString_atomicLong_converts() {
//         assertEquals("123", MapConversions.toString(new AtomicLong(123L), realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_bigDecimal_preservesScale() {
//         BigDecimal bd = BigDecimal.valueOf(12.34);
//         assertEquals("12.34", MapConversions.toString(bd, realConverter));
//     }

//     @Test
//     void toString_bigInteger_converts() {
//         BigInteger bi = new BigInteger("12345678901234567890");
//         assertEquals("12345678901234567890", MapConversions.toString(bi, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_pattern_converts() {
//         Pattern p = Pattern.compile("\\d+");
//         assertEquals("\\d+", MapConversions.toString(p, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_charBuffer_converts() {
//         CharBuffer cb = CharBuffer.wrap("charbuf");
//         assertEquals("charbuf", MapConversions.toString(cb, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_enum_converts() {
//         assertEquals("MONDAY", MapConversions.toString(DayOfWeek.MONDAY, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_stringBuilder_converts() {
//         assertEquals("builder", MapConversions.toString(new StringBuilder("builder"), realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_stringBuffer_converts() {
//         assertEquals("buffer", MapConversions.toString(new StringBuffer("buffer"), realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapValueNull_returnsStringNull() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", null);
//         assertEquals("null", MapConversions.toString(map, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapVKeyNull_returnsStringNull() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("_v", null);
//         assertEquals("null", MapConversions.toString(map, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapValueNull_precedenceOverVKey() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", null);
//         map.put("_v", "fallback");
//         assertEquals("null", MapConversions.toString(map, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapWithListValue_usesListToString() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", Arrays.asList(1, 2, 3));
//         assertEquals("[1, 2, 3]", MapConversions.toString(map, realConverter));
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_nullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toString("some string", null), "When the supplied Converter instance is null the method should throw NullPointerException");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapWithNonStringKey_throwsClassCastException() {
//         @SuppressWarnings("unchecked")
//         Map rawMap = new HashMap<>();
//         // key is Integer, not String
//         rawMap.put(123, "value");
//         // Cast to Map<String,Object> to trigger the internal cast that leads to CCE
//         Map<String, Object> map = rawMap;
//         assertThrows(ClassCastException.class, () -> MapConversions.toString(map, realConverter), "If the source map contains a key that is not a String, a ClassCastException should be thrown");
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_mapValueThrowingToString_propagatesRuntimeException() {
//         class BadToString {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("bad toString");
//             }
//         }
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", new BadToString());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> MapConversions.toString(map, realConverter), "RuntimeException from value's toString() should propagate");
//         assertEquals("bad toString", ex.getMessage());
//     }

    // -------------------------------------------------------------------------
//     @Test
//     void toString_invalidLocaleConstruction_propagatesNPE() {
//         assertThrows(NullPointerException.class, () -> {
//             // throws NPE
//             Locale locale = new Locale(null, "US");
//             MapConversions.toString(locale, realConverter);
//         }, "Creating a Locale with null language throws NullPointerException; toString should not swallow it");
//     }
}