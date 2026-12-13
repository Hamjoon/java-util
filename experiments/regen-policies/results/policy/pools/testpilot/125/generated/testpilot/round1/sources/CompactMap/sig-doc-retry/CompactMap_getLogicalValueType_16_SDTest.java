package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class CompactMap_getLogicalValueType_16_SDTest {

    @Test
    public void testGetLogicalValueType() throws Exception {
        // Obtain the protected method and make it accessible
        Method getLogicalValueType = CompactMap.class.getDeclaredMethod("getLogicalValueType");
        getLogicalValueType.setAccessible(true);

        // Obtain the enum class (CompactMap$LogicalValueType)
        Class<?> enumClass = Class.forName("com.cedarsoftware.util.CompactMap$LogicalValueType");

        // Create a fresh CompactMap instance for each scenario
        CompactMap<Object, Object> map = new CompactMap<>();

        // ---------- EMPTY ----------
        resetFields(map);
        Enum<?> empty = (Enum<?>) getLogicalValueType.invoke(map);
        assertEquals("EMPTY state expected", enumConstant(enumClass, "EMPTY"), empty);

        // ---------- OBJECT ----------
        resetFields(map);
        Field valueField = CompactMap.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(map, new Object());
        Enum<?> object = (Enum<?>) getLogicalValueType.invoke(map);
        assertEquals("OBJECT state expected", enumConstant(enumClass, "OBJECT"), object);

        // ---------- ENTRY ----------
        resetFields(map);
        Field entryField = CompactMap.class.getDeclaredField("entry");
        entryField.setAccessible(true);
        Map.Entry<String, String> entry = new AbstractMap.SimpleEntry<>("k", "v");
        entryField.set(map, entry);
        Enum<?> entryEnum = (Enum<?>) getLogicalValueType.invoke(map);
        assertEquals("ENTRY state expected", enumConstant(enumClass, "ENTRY"), entryEnum);

        // ---------- MAP ----------
        resetFields(map);
        Field mapField = CompactMap.class.getDeclaredField("map");
        mapField.setAccessible(true);
        Map<String, String> backingMap = new HashMap<>();
        backingMap.put("a", "b");
        mapField.set(map, backingMap);
        Enum<?> mapEnum = (Enum<?>) getLogicalValueType.invoke(map);
        assertEquals("MAP state expected", enumConstant(enumClass, "MAP"), mapEnum);

        // ---------- ARRAY ----------
        resetFields(map);
        Field arrayField = CompactMap.class.getDeclaredField("array");
        arrayField.setAccessible(true);
        arrayField.set(map, new Object[0]);
        Enum<?> arrayEnum = (Enum<?>) getLogicalValueType.invoke(map);
        assertEquals("ARRAY state expected", enumConstant(enumClass, "ARRAY"), arrayEnum);
    }

    /**
     * Returns the enum constant with the given name from the supplied enum class.
     */
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static Enum<?> enumConstant(Class<?> enumClass, String name) {
        return Enum.valueOf((Class<? extends Enum>) enumClass, name);
    }

    /**
     * Resets all internal fields of a CompactMap instance to {@code null}.
     */
    private static void resetFields(CompactMap<?, ?> map) throws Exception {
        for (String fieldName : new String[]{"value", "entry", "map", "array"}) {
            try {
                Field f = CompactMap.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(map, null);
            } catch (NoSuchFieldException ignored) {
                // If the implementation changes, ignore missing fields – the test will still be valid for the ones that exist.
            }
        }
    }
}
