package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import org.junit.Before;
import java.util.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.time.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class ConverterTest {

    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        // Mock a minimal ConverterOptions – only the overrides map is required for the constructor.
        options = mock(ConverterOptions.class);
        when(options.getConverterOverrides()).thenReturn(new HashMap<>());
        converter = new Converter(options);
    }

    /*** Basic null handling – Void conversion should return null for wrapper types ***/
    @Test
    public void testNullToWrapperConversion() {
        Integer result = converter.convert(null, Integer.class);
        assertNull("Null source should convert to null for wrapper types", result);
    }

    /*** Simple String → Integer conversion (factory conversion) ***/
    @Test
    public void testStringToInteger() {
        Integer result = converter.convert("12345", Integer.class);
        assertEquals(Integer.valueOf(12345), result);
    }

    /*** Integer → Boolean conversion (non‑zero becomes true) ***/
    @Test
    public void testIntegerToBoolean() {
        Boolean trueResult = converter.convert(7, Boolean.class);
        Boolean falseResult = converter.convert(0, Boolean.class);
        assertTrue("Non‑zero integer should become true", trueResult);
        assertFalse("Zero integer should become false", falseResult);
    }

    /*** Boolean → Byte conversion (true → 1, false → 0) ***/
    @Test
    public void testBooleanToByte() {
        Byte trueByte = converter.convert(Boolean.TRUE, Byte.class);
        Byte falseByte = converter.convert(Boolean.FALSE, Byte.class);
        assertEquals(Byte.valueOf((byte)1), trueByte);
        assertEquals(Byte.valueOf((byte)0), falseByte);
    }

    /*** Inherited conversion: Integer → Number (Number is a superclass of Integer) ***/
    @Test
    public void testInheritedConversionToSuperclass() {
        Number result = converter.convert(42, Number.class);
        assertTrue("Result should be an instance of Number", result instanceof Number);
        assertEquals(42, result.intValue());
    }

    /*** Unsupported conversion should throw IllegalArgumentException ***/
    @Test(expected = IllegalArgumentException.class)
    public void testUnsupportedConversionThrows() {
        converter.convert(new Object(), String.class);
    }

    /*** Adding a custom conversion overrides the factory conversion ***/
    @Test
    public void testAddCustomConversionOverridesFactory() {
        // custom conversion: any String → Integer returns constant 42
        Convert<Integer> custom = (from, conv) -> 42;
        converter.addConversion(String.class, Integer.class, custom);

        Integer result = converter.convert("any string", Integer.class);
        assertEquals(Integer.valueOf(42), result);
    }

    /*** isDirectConversionSupportedFor – direct factory conversion ***/
    @Test
    public void testIsDirectConversionSupportedFor() {
        assertTrue(converter.isDirectConversionSupportedFor(String.class, Integer.class));
        // Direct conversion for Void → Integer exists (returns null)
        assertTrue(converter.isDirectConversionSupportedFor(Void.class, Integer.class));
        // No direct conversion from Object → String
        assertFalse(converter.isDirectConversionSupportedFor(Object.class, String.class));
    }

    /*** isConversionSupportedFor – includes inheritance ***/
    @Test
    public void testIsConversionSupportedFor() {
        // Direct conversion
        assertTrue(converter.isConversionSupportedFor(String.class, Integer.class));
        // Inherited conversion (Integer → Number)
        assertTrue(converter.isConversionSupportedFor(Integer.class, Number.class));
        // Not supported at all
        assertFalse(converter.isConversionSupportedFor(Object.class, Locale.class));
    }

    /*** getSupportedConversions returns human‑readable map ***/
    @Test
    public void testGetSupportedConversions() {
        Map<String, Set<String>> map = converter.getSupportedConversions();
        // Spot‑check a few expected entries
        assertThat(map, hasKey("String"));
        Set<String> targets = map.get("String");
        assertThat(targets, hasItem("Integer"));
        assertThat(targets, hasItem("Boolean"));
        assertThat(targets, hasItem("Byte"));
    }

    /*** allSupportedConversions returns class‑level map ***/
    @Test
    public void testAllSupportedConversions() {
        Map<Class<?>, Set<Class<?>>> map = converter.allSupportedConversions();
        // Spot‑check a few expected entries
        assertTrue(map.containsKey(String.class));
        Set<Class<?>> targets = map.get(String.class);
        assertTrue(targets.contains(Integer.class));
        assertTrue(targets.contains(Boolean.class));
        assertTrue(targets.contains(Byte.class));
    }

    /*** ClassLevel compareTo ordering – level first, then class vs interface ***/
    @Test
    public void testClassLevelComparison() {
        // Level 0 (the class itself)
        Converter.ClassLevel levelZero = new Converter.ClassLevel(String.class, 0);
        // Level 1 (superclass)
        Converter.ClassLevel levelOne = new Converter.ClassLevel(Object.class, 1);
        // Interface (Comparable) at level 1
        Converter.ClassLevel comparableLevel = new Converter.ClassLevel(Comparable.class, 1);

        // levelZero < levelOne because 0 < 1
        assertTrue(levelZero.compareTo(levelOne) < 0);
        // levelOne and comparableLevel have same level; class should come before interface
        assertTrue(levelOne.compareTo(comparableLevel) < 0);
        // Reverse order
        assertTrue(comparableLevel.compareTo(levelOne) > 0);
        // Same class and level => 0
        Converter.ClassLevel anotherLevelZero = new Converter.ClassLevel(String.class, 0);
        assertEquals(0, levelZero.compareTo(anotherLevelZero));
    }

    /*** Verify that a conversion added via addConversion is stored in USER_DB ***/
    @Test
    public void testUserDatabaseContainsAddedConversion() {
        Convert<BigInteger> custom = (from, conv) -> new BigInteger("999");
        converter.addConversion(String.class, BigInteger.class, custom);
        // Direct check via isDirectConversionSupportedFor
        assertTrue(converter.isDirectConversionSupportedFor(String.class, BigInteger.class));
        // Actual conversion
        BigInteger result = converter.convert("ignored", BigInteger.class);
        assertEquals(new BigInteger("999"), result);
    }

    /*** Conversion of a primitive type via wrapper promotion ***/
    @Test
    public void testPrimitiveTargetConversion() {
        // Convert String to int (primitive) – should use wrapper promotion internally
        int result = converter.convert("256", int.class);
        assertEquals(256, result);
    }

    /*** Conversion of a Map containing the special value key "_v" ***/
    @Test
    public void testMapConversionUsingValueKey() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "777");
        Integer result = converter.convert(map, Integer.class);
        assertEquals(Integer.valueOf(777), result);
    }

    /*** Verify that converting a String to a UUID works (factory conversion) ***/
    @Test
    public void testStringToUUID() {
        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = converter.convert(uuidStr, UUID.class);
        assertEquals(UUID.fromString(uuidStr), uuid);
    }

    /*** Verify that converting a UUID back to a String works ***/
    @Test
    public void testUUIDToString() {
        UUID uuid = UUID.randomUUID();
        String str = converter.convert(uuid, String.class);
        assertEquals(uuid.toString(), str);
    }

    /*** Verify conversion of a LocalDate to a String ***/
    @Test
    public void testLocalDateToString() {
        LocalDate date = LocalDate.of(2023, Month.MARCH, 15);
        String result = converter.convert(date, String.class);
        assertEquals(date.toString(), result);
    }

    /*** Verify conversion of a String to a LocalDate ***/
    @Test
    public void testStringToLocalDate() {
        String text = "2022-12-31";
        LocalDate date = converter.convert(text, LocalDate.class);
        assertEquals(LocalDate.of(2022, 12, 31), date);
    }

    /*** Verify conversion of a Duration to a Long (milliseconds) ***/
    @Test
    public void testDurationToLong() {
        Duration duration = Duration.ofSeconds(90);
        Long millis = converter.convert(duration, Long.class);
        assertEquals(Long.valueOf(duration.toMillis()), millis);
    }

    /*** Verify conversion of a Long to a Duration ***/
    @Test
    public void testLongToDuration() {
        Long millis = 12345L;
        Duration duration = converter.convert(millis, Duration.class);
        assertEquals(Duration.ofMillis(millis), duration);
    }
}
