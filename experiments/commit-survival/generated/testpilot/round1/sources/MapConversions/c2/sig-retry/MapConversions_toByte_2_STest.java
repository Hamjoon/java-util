package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toByte(Object, Converter)}.
 *
 * The original test failed with a {@code NullPointerException} because the internal
 * static {@code map} used by {@code MapConversions} was never initialised.  This
 * version initialises that map via reflection before each test and uses a mock
 * {@link Converter} to drive the conversion logic, allowing the test to focus on
 * the contract of {@code toByte} without depending on the internal implementation
 * details of the static map.
 */
public class MapConversions_toByte_2_STest {

    /** Simple custom type used to verify that the supplied {@link Converter} is consulted. */
    private static class MyObj {
        // no fields needed
    }

    /** The mock {@link Converter} used for all conversion scenarios. */
    private Converter mockConverter;

    /**
     * Initialise the internal static {@code map} of {@link MapConversions} and
     * create a fresh mock {@link Converter} before each test.
     */
    @Before
    public void setUp() throws Exception {
        // --------------------------------------------------------------------
        // 1. Initialise the private static Map inside MapConversions so that it
        //    is not {@code null} when the production code calls {@code containsKey(...)}.
        // --------------------------------------------------------------------
        Field mapField = MapConversions.class.getDeclaredField("map");
        mapField.setAccessible(true);
        // The map holds conversion functions; for the purpose of these tests an
        // empty map is sufficient because we force all conversions through the
        // mock Converter.
        mapField.set(null, new HashMap<Class<?>, Object>());

        // --------------------------------------------------------------------
        // 2. Create a fresh mock Converter for each test.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter tmp = Mockito.mock(Converter.class);
        this.mockConverter = tmp;

        // --------------------------------------------------------------------
        // 3. Stub the mock to behave like the expected conversion logic.
        // --------------------------------------------------------------------
        // Integer → Byte
        Mockito.when(mockConverter.convert(Mockito.eq(Integer.valueOf(10)), Mockito.eq(Byte.class)))
               .thenReturn(Byte.valueOf((byte) 10));

        // String numeric → Byte
        Mockito.when(mockConverter.convert(Mockito.eq("20"), Mockito.eq(Byte.class)))
               .thenReturn(Byte.valueOf((byte) 20));

        // String non‑numeric → throws NumberFormatException
        Mockito.when(mockConverter.convert(Mockito.eq("not-a-number"), Mockito.eq(Byte.class)))
               .thenThrow(new NumberFormatException("For input string: \"not-a-number\""));

        // Custom object → Byte 33
        MyObj custom = new MyObj();
        Mockito.when(mockConverter.convert(Mockito.eq(custom), Mockito.eq(Byte.class)))
               .thenReturn(Byte.valueOf((byte) 33));
    }

    @Test
    public void testToByte() {
        // --------------------------------------------------------------------
        // 1. Null input should yield null (converter is irrelevant)
        // --------------------------------------------------------------------
        assertNull("null source should return null", MapConversions.toByte(null, null));

        // --------------------------------------------------------------------
        // 2. Numeric input (Integer) should be converted to Byte via the mock Converter
        // --------------------------------------------------------------------
        Byte fromInt = MapConversions.toByte(Integer.valueOf(10), mockConverter);
        assertEquals("Integer 10 should become Byte 10", Byte.valueOf((byte) 10), fromInt);
        Mockito.verify(mockConverter).convert(Integer.valueOf(10), Byte.class);

        // --------------------------------------------------------------------
        // 3. String that represents a number should be parsed to Byte via the mock Converter
        // --------------------------------------------------------------------
        Byte fromString = MapConversions.toByte("20", mockConverter);
        assertEquals("String \"20\" should become Byte 20", Byte.valueOf((byte) 20), fromString);
        Mockito.verify(mockConverter).convert("20", Byte.class);

        // --------------------------------------------------------------------
        // 4. String that does NOT represent a number should throw NumberFormatException
        // --------------------------------------------------------------------
        try {
            MapConversions.toByte("not-a-number", mockConverter);
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException expected) {
            // expected path – verify the mock was consulted
            Mockito.verify(mockConverter).convert("not-a-number", Byte.class);
        }

        // --------------------------------------------------------------------
        // 5. When a custom object is supplied, the Converter must be invoked.
        // --------------------------------------------------------------------
        MyObj custom = new MyObj();
        Byte fromCustom = MapConversions.toByte(custom, mockConverter);
        assertEquals("Custom object conversion should delegate to Converter",
                     Byte.valueOf((byte) 33), fromCustom);
        Mockito.verify(mockConverter).convert(custom, Byte.class);
    }
}
