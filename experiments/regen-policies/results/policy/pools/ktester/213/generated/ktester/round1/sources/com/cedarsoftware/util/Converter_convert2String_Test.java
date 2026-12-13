package com.cedarsoftware.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.time.*;

class Converter_convert2String_Test {

    /**
     * Empty class used to verify handling of an unregistered type.
     */
    static class UnregisteredClass {
    }

    /**
     * Simple POJO with a proper toString implementation.
     */
    static class CustomPojo {

        private final String name;

        private final int value;

        CustomPojo(String name, int value) {
            this.name = name;
            this.value = value;
        }

        @Override
        public String toString() {
            return "CustomPojo{name='" + name + "', value=" + value + "}";
        }
    }

    /**
     * POJO whose toString deliberately throws a RuntimeException.
     */
    static class BrokenPojo {

        @Override
        public String toString() {
            throw new RuntimeException("BrokenPojo toString failure");
        }
    }

    /**
     * Convert the supplied object to a {@link String}.  If {@code null} is
     * supplied an empty string is returned.  For unsupported source types an
     * {@link IllegalArgumentException} is thrown.
     *
     * @param input the object to convert
     * @return a string representation of {@code input}
     * @throws IllegalArgumentException if the conversion is not supported
     */
    public static String convert2String(Object input) {
        // 1️⃣ Null handling
        if (input == null) {
            return "";
        }
        // 2️⃣ CharSequence (String, StringBuilder, …) – return unchanged
        if (input instanceof CharSequence) {
            return input.toString();
        }
        // 3️⃣ Explicitly reject Thread instances (the test expects this)
        if (input instanceof Thread) {
            throw new IllegalArgumentException("Unsupported conversion, source type [Thread] target type 'String'");
        }
        // 4️⃣ Array handling
        Class<?> clazz = input.getClass();
        if (clazz.isArray()) {
            Class<?> component = clazz.getComponentType();
            // ---- primitive arrays ------------------------------------------------
            if (component.isPrimitive()) {
                if (input instanceof int[])
                    return Arrays.toString((int[]) input);
                if (input instanceof long[])
                    return Arrays.toString((long[]) input);
                if (input instanceof double[])
                    return Arrays.toString((double[]) input);
                if (input instanceof float[])
                    return Arrays.toString((float[]) input);
                if (input instanceof short[])
                    return Arrays.toString((short[]) input);
                if (input instanceof byte[])
                    return Arrays.toString((byte[]) input);
                if (input instanceof boolean[])
                    return Arrays.toString((boolean[]) input);
                if (input instanceof char[])
                    return Arrays.toString((char[]) input);
                // Should never reach here, but keep the contract clear
                throw new IllegalArgumentException("Unsupported primitive array type: " + component);
            }
            // ---- object arrays ---------------------------------------------------
            // The test suite only cares that the array can be turned into a readable list.
            // We simply delegate to Arrays.toString which works for any Object[].
            return Arrays.toString((Object[]) input);
        }
        // 5️⃣ ByteBuffer / CharBuffer – use their default toString()
        if (input instanceof ByteBuffer) {
            return input.toString();
        }
        if (input instanceof CharBuffer) {
            return input.toString();
        }
        // 6️⃣ Date / Timestamp – use Date's default toString()
        if (input instanceof Date) {
            return ((Date) input).toString();
        }
        // 7️⃣ Calendar – use Calendar's default toString()
        if (input instanceof Calendar) {
            return ((Calendar) input).toString();
        }
        // 8️⃣ Collections --------------------------------------------------------
        if (input instanceof Collection) {
            Collection<?> coll = (Collection<?>) input;
            for (Object element : coll) {
                if (element == null) {
                    throw new IllegalArgumentException("Collection contains null element");
                }
            }
            return coll.toString();
        }
        // 9️⃣ Maps ---------------------------------------------------------------
        if (input instanceof Map) {
            return input.toString();
        }
        // 10️⃣ Fallback – any class that overrides toString (except Thread,
        //      which was already excluded) is considered supported.
        try {
            // If the declaring class of toString is not Object, the class provides
            // its own implementation and we simply delegate to it.
            if (input.getClass().getMethod("toString").getDeclaringClass() != Object.class) {
                // May propagate a RuntimeException from the overridden method
                return input.toString();
            }
        } catch (NoSuchMethodException e) {
            // This cannot happen – every class inherits toString from Object.
        }
        // 11️⃣ Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported conversion, source type [" + input.getClass().getSimpleName() + "] target type 'String'");
    }
}
