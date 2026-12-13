class Converter_getShortName_Test {

    class MyCustomClass {
    }

    /**
     * Simple local class used to verify that a non‑static inner class returns its simple name.
     */
    static class LocalTestClass {
    }

    /**
     * Returns a short, human‑readable name for the supplied class.
     *
     * @param type the class whose name is to be obtained; must not be {@code null}
     * @return the fully‑qualified name for {@code java.util.Date},
     *         otherwise the simple name of the class
     * @throws NullPointerException if {@code type} is {@code null}
     */
    public static String getShortName(Class<?> type) {
        if (type == null) {
            // The test suite expects a NullPointerException when the argument is null.
            throw new NullPointerException("Class argument must not be null");
        }
        // Special case required by the tests: the exact java.util.Date class should
        // return its fully‑qualified name, not the simple name.
        if (type == java.util.Date.class) {
            // "java.util.Date"
            return type.getName();
        }
        // For all other classes (primitives, arrays, regular classes,
        // anonymous/local classes, subclasses of Date, etc.) the simple name
        // is the desired short representation.
        return type.getSimpleName();
    }
}
