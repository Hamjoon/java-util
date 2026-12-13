package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link ClassUtilities#newInstance(Converter, Class, Collection)}.
 */
public class ClassUtilities_newInstance_17_SDTest {

    /** Simple Converter implementation that supplies default primitive values when the source is null. */
    static class SimpleConverter implements Converter {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source == null) {
                if (target.isPrimitive()) {
                    if (target == int.class)    return (T) Integer.valueOf(0);
                    if (target == long.class)   return (T) Long.valueOf(0L);
                    if (target == double.class) return (T) Double.valueOf(0.0);
                    if (target == float.class)  return (T) Float.valueOf(0f);
                    if (target == short.class)  return (T) Short.valueOf((short)0);
                    if (target == byte.class)   return (T) Byte.valueOf((byte)0);
                    if (target == char.class)   return (T) Character.valueOf('\0');
                    if (target == boolean.class)return (T) Boolean.FALSE;
                }
                return null;
            }
            return (T) source;
        }
    }

    /** Class with only a no‑arg constructor. */
    public static class NoArgClass {
        final int value = 5;
    }

    /** Class with several constructors to exercise argument matching. */
    public static class ArgClass {
        String s;
        int i;

        public ArgClass() {
            this.s = "default";
            this.i = -1;
        }

        public ArgClass(String s, int i) {
            this.s = s;
            this.i = i;
        }

        public ArgClass(String s) {
            this.s = s;
            this.i = 0;
        }
    }

    @Test
    public void testNewInstance() {
        Converter converter = new SimpleConverter();

        // 1. No‑arg instantiation (argument collection is null)
        Object o1 = ClassUtilities.newInstance(converter, NoArgClass.class, null);
        assertTrue(o1 instanceof NoArgClass);
        assertEquals(5, ((NoArgClass) o1).value);

        // 2. Instantiation with matching constructor arguments
        Collection<?> args2 = Arrays.asList("testString", 42);
        Object o2 = ClassUtilities.newInstance(converter, ArgClass.class, args2);
        assertTrue(o2 instanceof ArgClass);
        ArgClass ac2 = (ArgClass) o2;
        assertEquals("testString", ac2.s);
        assertEquals(42, ac2.i);

        // 3. Instantiation where a primitive argument is null – converter supplies default (0)
        Collection<?> args3 = Arrays.asList("onlyString", null);
        Object o3 = ClassUtilities.newInstance(converter, ArgClass.class, args3);
        assertTrue(o3 instanceof ArgClass);
        ArgClass ac3 = (ArgClass) o3;
        assertEquals("onlyString", ac3.s);
        assertEquals(0, ac3.i); // default supplied by SimpleConverter
    }
}
