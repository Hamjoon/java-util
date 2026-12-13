package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.net.URI;
import java.net.URL;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toStringBuilder_Test {

    /**
     * Converter used for all tests – created once because it has no mutable state that affects the tested method.
     */
    private static Converter converter;

    /**
     * Converter used for the majority of tests – it has no mutable state that influences the method under test.
     */
    private static Converter defaultConverter;

    @Mock
    Converter mockConverter;

    /**
     * Simple POJO used in tests that require a custom object.
     */
    static class TestBean {

        private final String name;

        private final int id;

        TestBean(String name, int id) {
            this.name = name;
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return "TestBean{name=" + name + ", id=" + id + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter requires a ConverterOptions instance.
//         defaultConverter = new Converter(new ConverterOptions());
        // Use the same instance for the tests that reference the static 'converter' field.
        converter = defaultConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the test tidy.
        converter = null;
        defaultConverter = null;
    }

    @Test
    void toStringBuilder_WithSimpleValueMap_ReturnsBuilderContainingValue() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.VALUE, "hello world");
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        assertNotNull(sb, "Resulting StringBuilder should not be null");
        assertEquals("hello world", sb.toString(), "StringBuilder should contain the map's 'value' entry");
    }

    @Test
    void toStringBuilder_WithEmptyMap_ReturnsEmptyBuilder() {
        Map<String, Object> source = new HashMap<>();
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        assertNotNull(sb, "Resulting StringBuilder should not be null even for an empty map");
        assertEquals("", sb.toString(), "StringBuilder should be empty when the source map has no relevant data");
    }

    @Test
    void toStringBuilder_WithNullSource_ReturnsNull() {
        Object source = null;
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        assertNull(sb, "Result should be null when the source object is null");
    }

    @Test
    void toStringBuilder_WithNonMapObject_UsesConverterToString() {
        Integer source = 12345;
        StringBuilder sb = MapConversions.toStringBuilder(source, converter);
        assertNotNull(sb, "Resulting StringBuilder should not be null for a non‑map source");
        assertEquals("12345", sb.toString(), "StringBuilder should contain the string representation of the source");
    }

    @Test
    void toStringBuilder_NullFromAndNullConverter_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuilder(null, null));
    }

    @Test
    void toStringBuilder_MapWithMultipleEntries_RendersAllPairs() {
        Map<String, Object> source = new HashMap<>();
        source.put("key", "value");
        source.put("number", 42);
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("key=value"));
        assertTrue(result.contains("number=42"));
        assertTrue(result.startsWith("{") && result.endsWith("}"));
    }

    @Test
    void toStringBuilder_WithStringBuilderInput_PreservesContent() {
        StringBuilder original = new StringBuilder("pre‑existing");
        StringBuilder sb = MapConversions.toStringBuilder(original, null);
        assertNotNull(sb);
        assertEquals("pre‑existing", sb.toString());
    }

    @Test
    void toStringBuilder_CustomObject_UsesConverterResult() {
        TestBean bean = new TestBean("xyz", 999);
        Map<String, Object> mockMap = new LinkedHashMap<>();
        mockMap.put("customKey", "customValue");
        mockMap.put("inner", Map.of("year", 2021, "month", 7));
        when(mockConverter.convert(eq(bean), any())).thenReturn(mockMap);
        StringBuilder sb = MapConversions.toStringBuilder(bean, mockConverter);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("customKey=customValue"));
        assertTrue(result.contains("inner={year=2021, month=7}") || result.contains("inner={month=7, year=2021}"));
    }

    @Test
    void toStringBuilder_NestedMapWithSpecialKeys_RendersNestedStructure() {
        Map<String, Object> inner = new HashMap<>();
        inner.put("day", 5);
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.V, "inner");
        source.put(MapConversions.VALUE, inner);
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("_v=inner"));
        assertTrue(result.contains("value={day=5}") || result.contains("value={day=5}"));
    }

    @Test
    void toStringBuilder_DateTimeSpecialKeys_RenderIsoStrings() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.DATE, LocalDate.of(2022, 5, 17));
        source.put(MapConversions.TIME, LocalTime.of(14, 30, 45));
        source.put(MapConversions.ZONE, ZoneId.of("Europe/Paris"));
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("date=2022-05-17"));
        assertTrue(result.contains("time=14:30:45"));
        assertTrue(result.contains("zone=Europe/Paris"));
    }

    @Test
    void toStringBuilder_MixedDateComponents_RenderCorrectly() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.YEAR, Year.of(1999));
        source.put(MapConversions.MONTH, Month.DECEMBER);
        source.put(MapConversions.DAY, 31);
        source.put(MapConversions.HOUR, 23);
        source.put(MapConversions.MINUTE, 59);
        source.put(MapConversions.SECOND, 59);
        source.put(MapConversions.NANOS, 123456789L);
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("year=1999"));
        assertTrue(result.contains("month=DECEMBER"));
        assertTrue(result.contains("day=31"));
        assertTrue(result.contains("hour=23"));
        assertTrue(result.contains("minute=59"));
        assertTrue(result.contains("second=59"));
        assertTrue(result.contains("nanos=123456789"));
    }

    @Test
    void toStringBuilder_OffsetKeys_RenderCorrectly() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.OFFSET, ZoneOffset.ofHoursMinutes(5, 30));
        source.put(MapConversions.OFFSET_HOUR, 5);
        source.put(MapConversions.OFFSET_MINUTE, 30);
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("offset=+05:30"));
        assertTrue(result.contains("offsetHour=5"));
        assertTrue(result.contains("offsetMinute=30"));
    }

    @Test
    void toStringBuilder_AtomicBoolean_RendersBooleanValue() {
        StringBuilder sb = MapConversions.toStringBuilder(new AtomicBoolean(true), null);
        assertNotNull(sb);
        assertEquals("true", sb.toString());
    }

    @Test
    void toStringBuilder_AtomicInteger_RendersIntValue() {
        StringBuilder sb = MapConversions.toStringBuilder(new AtomicInteger(12345), null);
        assertNotNull(sb);
        assertEquals("12345", sb.toString());
    }

    @Test
    void toStringBuilder_AtomicLong_RendersLongValue() {
        StringBuilder sb = MapConversions.toStringBuilder(new AtomicLong(9876543210L), null);
        assertNotNull(sb);
        assertEquals("9876543210", sb.toString());
    }

    @Test
    void toStringBuilder_SpecialKeysWithNullValues_RenderLiteralNull() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.DATE, null);
        source.put(MapConversions.TIME, null);
        source.put(MapConversions.ZONE, null);
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("date=null"));
        assertTrue(result.contains("time=null"));
        assertTrue(result.contains("zone=null"));
    }

    @Test
    void toStringBuilder_WithStringInput_ReturnsBuilderWithSameContent() {
        String source = "Just a plain string";
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals("Just a plain string", sb.toString());
    }

    @Test
    void toStringBuilder_WithStringBufferInput_ReturnsBuilderWithSameContent() {
        StringBuffer source = new StringBuffer("buffer content");
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals("buffer content", sb.toString());
    }

    @Test
    void toStringBuilder_LocaleComponents_RenderAsStrings() {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.LANGUAGE, "en");
        source.put(MapConversions.COUNTRY, "US");
        source.put(MapConversions.SCRIPT, "Latn");
        source.put(MapConversions.VARIANT, "POSIX");
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("language=en"));
        assertTrue(result.contains("country=US"));
        assertTrue(result.contains("script=Latn"));
        assertTrue(result.contains("variant=POSIX"));
    }

    @Test
    void toStringBuilder_ClassAndThrowableKeys_RenderCorrectly() {
        IllegalArgumentException cause = new IllegalArgumentException("bad");
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.CLASS, LocalDateTime.class);
        source.put(MapConversions.MESSAGE, "sample message");
        source.put(MapConversions.CAUSE, cause);
        source.put(MapConversions.CAUSE_MESSAGE, "bad");
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("class=java.time.LocalDateTime"));
        assertTrue(result.contains("message=sample message"));
        assertTrue(result.contains("cause=java.lang.IllegalArgumentException: bad"));
        assertTrue(result.contains("causeMessage=bad"));
    }

    @Test
    void toStringBuilder_UriAndUrlKeys_RenderToString() throws Exception {
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.URI_KEY, URI.create("https://example.com"));
        source.put(MapConversions.URL_KEY, new URL("https://example.org"));
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("URI=https://example.com"));
        assertTrue(result.contains("URL=https://example.org"));
    }

    @Test
    void toStringBuilder_UuidKey_RenderUuidString() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.UUID, uuid);
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("UUID=" + uuid.toString()));
    }

    @Test
    void toStringBuilder_UuidWithBitFields_RenderAllThreeEntries() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> source = new HashMap<>();
        source.put(MapConversions.UUID, uuid);
        source.put(MapConversions.MOST_SIG_BITS, uuid.getMostSignificantBits());
        source.put(MapConversions.LEAST_SIG_BITS, uuid.getLeastSignificantBits());
        StringBuilder sb = MapConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        String result = sb.toString();
        assertTrue(result.contains("UUID=" + uuid.toString()));
        assertTrue(result.contains("mostSigBits=" + uuid.getMostSignificantBits()));
        assertTrue(result.contains("leastSigBits=" + uuid.getLeastSignificantBits()));
    }

    @Test
    void toStringBuilder_WithIntArray_ThrowsIllegalArgumentException() {
        int[] source = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_WithDateInstance_ThrowsIllegalArgumentException() {
        Date source = new Date();
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_MapWithNonStringKey_ThrowsClassCastException() {
        Map<Object, Object> source = new HashMap<>();
        source.put(123, "numericKey");
        source.put("valid", "value");
        assertThrows(ClassCastException.class, () -> MapConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_MapWithNullKey_ThrowsNullPointerException() {
        Map<String, Object> source = new HashMap<>();
        source.put(null, "nullKey");
        source.put("valid", "value");
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_CustomObjectWithoutConverter_ThrowsNullPointerException() {
        TestBean bean = new TestBean("noConverter", 0);
        assertThrows(NullPointerException.class, () -> MapConversions.toStringBuilder(bean, null));
    }
}