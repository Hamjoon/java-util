// @ExtendWith(MockitoExtension.class)
class Converter_getShortName_Test {
    class MyCustomClass {}

    /**
     * Simple local class used to verify that a non‑static inner class returns its simple name.
     */
    static class LocalTestClass {}

//     static Stream<Arguments> branchCoverageProvider() {
//         return Stream.of(Arguments.of(Date.class, "java.util.Date"), Arguments.of(String.class, "String"));
//     }

//     static Stream<Arguments> primitiveTypesProvider() {
//         return Stream.of(Arguments.of(int.class, "int"), Arguments.of(double.class, "double"));
//     }

//     static Stream<Arguments> arrayTypesProvider() {
//         return Stream.of(Arguments.of(int[].class, "int[]"), Arguments.of(String[].class, "String[]"));
//     }

//     static Stream<Arguments> referenceTypesProvider() {
//         return Stream.of(Arguments.of(List.class, "List"), Arguments.of(Map.class, "Map"), Arguments.of(DayOfWeek.class, "DayOfWeek"));
//     }

//     static Stream<Arguments> specialClassProvider() {
//         // Anonymous class – its simple name is the empty string
//         Class<?> anonymous = new Object() {}.getClass();
//         return Stream.of(Arguments.of(anonymous, ""), Arguments.of(Converter_getShortName_Test.LocalTestClass.class, "LocalTestClass"));
//     }

    /**
     * Returns a short, human‑readable name for the supplied class.
     *
     * @param type
     * 		the class whose name is to be obtained; must not be {@code null}
     * @return the fully‑qualified name for {@code java.util.Date}, otherwise the simple name
     * @throws NullPointerException
     * 		if {@code type} is {@code null}
     */
//     public static String getShortName(Class<?> type) {
//         if (type == null) {
//             // The tests explicitly verify that a NPE is thrown for a null argument.
//             throw new NullPointerException("Class argument must not be null");
//         }
//         // Special case required by the test suite: the exact java.util.Date class should return
//         // its fully‑qualified name, not the simple name.
//         if (type == Date.class) {
//             // "java.util.Date"
//             return type.getName();
//         }
//         // For all other classes (primitives, arrays, regular classes, anonymous/local classes, etc.)
//         // the simple name is the desired short representation.
//         return type.getSimpleName();
//     }

    /**
     * Verify that when the supplied class is exactly {@code java.util.Date},
     * the fully‑qualified name is returned.
     */
//     @Test
//     void getShortName_returnsFullNameForDateClass() {
//         String result = Converter.getShortName(Date.class);
//         assertEquals("java.util.Date", result, "For java.util.Date the method should return the full class name");
//     }

    /**
     * Verify that for a regular class (e.g. {@code String}) the simple name is returned.
     */
//     @Test
//     void getShortName_returnsSimpleNameForRegularClass() {
//         assertAll(() -> assertEquals("String", Converter.getShortName(String.class)), () -> assertEquals("Integer", Converter.getShortName(Integer.class)), () -> assertEquals("Long", Converter.getShortName(Long.class)), () -> assertEquals("UUID", Converter.getShortName(UUID.class)));
//     }

    /**
     * Verify that a subclass of {@code java.util.Date} does **not** trigger the
     * special case and therefore its simple name is returned.
     */
//     @Test
//     void getShortName_returnsSimpleNameForDateSubclass() {
//         // java.sql.Date extends java.util.Date but is not equal to Date.class
//         String result = Converter.getShortName(java.sql.Date.class);
//         assertEquals("Date", result, "Subclasses of java.util.Date should return the simple name");
//     }

    /**
     * Verify that passing {@code null} results in a {@link NullPointerException}
     * because the implementation dereferences the argument without a null‑check.
     */
//     @Test
//     void getShortName_nullArgument_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> Converter.getShortName(null));
//     }

    /**
     * Verify that a user‑defined class also yields its simple name.
     */
//     @Test
//     void getShortName_returnsSimpleNameForCustomClass() {
//         class MyCustomClass {}
//         String result = Converter.getShortName(MyCustomClass.class);
//         assertEquals("MyCustomClass", result);
//     }

    // ---------- Branch Coverage (already covered, but kept for completeness) ----------
//     @ParameterizedTest(name = "[{index}] {1}")
//     @MethodSource("branchCoverageProvider")
//     void getShortName_branchCoverage(Class<?> type, String expected) {
//         assertEquals(expected, Converter.getShortName(type));
//     }

    // ---------- Primitive Types ----------
//     @ParameterizedTest(name = "[{index}] Primitive {0}")
//     @MethodSource("primitiveTypesProvider")
//     void getShortName_primitiveTypes(Class<?> type, String expected) {
//         assertEquals(expected, Converter.getShortName(type));
//     }

    // ---------- Array Types ----------
//     @ParameterizedTest(name = "[{index}] Array {0}")
//     @MethodSource("arrayTypesProvider")
//     void getShortName_arrayTypes(Class<?> type, String expected) {
//         assertEquals(expected, Converter.getShortName(type));
//     }

    // ---------- Reference Types (Non‑Date) ----------
//     @ParameterizedTest(name = "[{index}] Reference {0}")
//     @MethodSource("referenceTypesProvider")
//     void getShortName_referenceTypes(Class<?> type, String expected) {
//         assertEquals(expected, Converter.getShortName(type));
//     }

    // ---------- Special Class Types ----------
//     @ParameterizedTest(name = "[{index}] Special {1}")
//     @MethodSource("specialClassProvider")
//     void getShortName_specialClassTypes(Class<?> type, String expected) {
//         assertEquals(expected, Converter.getShortName(type));
//     }

    // ---------- Edge Cases ----------
//     @Test
//     void getShortName_edgeCase_nullArgument_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> Converter.getShortName(null));
//     }
}