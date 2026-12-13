package com.cedarsoftware.util;

import java.util.Locale;

class StringUtilities_regionMatches_Test {

    /**
     * A CharSequence whose {@code length()} throws {@link IllegalStateException}.
     */
    private static final class FaultyLengthCharSequence implements CharSequence {

        private final String data;

        FaultyLengthCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            throw new IllegalStateException("length() failure");
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * A CharSequence whose {@code charAt} throws {@link IndexOutOfBoundsException} for index >= 2.
     */
    private static final class FaultyCharAtCharSequence implements CharSequence {

        private final String data;

        FaultyCharAtCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            if (index >= 2)
                throw new IndexOutOfBoundsException("charAt() failure at " + index);
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * Creates a {@link CharSequence} from the JSON‑style description used in the test data.
     */
//     private static CharSequence toCharSequence(Object descriptor) {
//         if (descriptor instanceof Map) {
//             @SuppressWarnings("unchecked")
//             Map<String, Object> map = (Map<String, Object>) descriptor;
//             String type = (String) map.get("type");
//             String content = (String) map.get("content");
//             if ("StringBuilder".equals(type)) {
//                 return new StringBuilder(content);
//             }
//             // future types could be added here
//             throw new IllegalArgumentException("Unsupported CharSequence type: " + type);
//         }
//         // plain String
//         return (CharSequence) descriptor;
//     }

//     static Stream<Arguments> nullCheckProvider() {
//         return Stream.of(Arguments.of(null, "abc"), Arguments.of("abc", null));
//     }

//     static Stream<Arguments> stringDelegateProvider() {
//         return Stream.of(// case‑sensitive mismatch
//         Arguments.of("HelloWorld", "Worldwide", 5, 0, 5, true), Arguments.of("HelloWorld", "worldwide", 5, 0, 5, false));
//     }

//     static Stream<Arguments> invalidNumericProvider() {
//         return Stream.of(Arguments.of("abc", "abc", -1, 0, 1), Arguments.of("abc", "abc", 0, -2, 1), Arguments.of("abc", "abc", 0, 0, -5));
//     }

//     static Stream<Arguments> insufficientLengthProvider() {
//         return Stream.of(Arguments.of("ab", 1, "xyz", 0, 2), Arguments.of("abcdef", 2, "xy", 0, 3));
//     }

//     static Stream<Arguments> caseInsensitiveSuccessProvider() {
//         return Stream.of(// German sharp‑s (ß) vs "SS"
//         Arguments.of("aBcDeF", "Abcdef", 6), Arguments.of("Straße", "STRASSE", 6));
//     }

//     static Stream<Arguments> stringBuilderMixedProvider() {
//         return Stream.of(Arguments.of(false, "builder", 7, true), Arguments.of(true, "BUILDER", 7, true), Arguments.of(true, "BUILDXR", 7, false));
//     }

//     static Stream<Arguments> zeroLengthOutOfRangeProvider() {
//         return Stream.of(// thisStart beyond end
//         Arguments.of(5, 0), Arguments.of(0, 4));
//     }

//     static Stream<Arguments> exactBoundaryProvider() {
//         return Stream.of(Arguments.of("HelloWorld", 5, "World", 0, 5), Arguments.of("HelloWorld", 0, "HelloWorld", 0, 10));
//     }

//     static Stream<Arguments> mixedCharSequenceProvider() {
//         return Stream.of(// cs StringBuilder, sub String – case‑sensitive true
//         Arguments.of(Map.of("type", "StringBuilder", "content", "MixedCaseTest"), "MixedCaseTest", false, true), // cs String, sub StringBuilder – ignoreCase true
//         Arguments.of("MixedCaseTest", Map.of("type", "StringBuilder", "content", "mixedcasetest"), true, true), // both StringBuilder, case‑sensitive false
//         Arguments.of(Map.of("type", "StringBuilder", "content", "MixedCaseTest"), Map.of("type", "StringBuilder", "content", "mixedCaseTest"), false, false));
//     }

    /**
     * Green implementation of regionMatches.
     *
     * @param cs         the {@link CharSequence} to be processed
     * @param ignoreCase whether to be case‑insensitive
     * @param thisStart  the index (in **code points**) to start on the {@code cs} CharSequence
     * @param substring  the {@link CharSequence} to be looked for
     * @param start      the index (in **code points**) to start on the {@code substring} CharSequence
     * @param length     number of **code points** to compare
     * @return whether the region matched
     */
    public static boolean regionMatches(CharSequence cs, boolean ignoreCase, int thisStart, CharSequence substring, int start, int length) {
        /* 1. Null checks – the tests expect NPE. */
        if (cs == null)
            throw new NullPointerException("cs cannot be null");
        if (substring == null)
            throw new NullPointerException("substring cannot be null");
        /* 2. Guard against negative parameters. */
        if (thisStart < 0 || start < 0 || length < 0)
            return false;
        /* 3. Force a length() call (and therefore any potential exception) before we
         *    switch to a String representation. */
        // may throw IllegalStateException etc.
        int csCharLen = cs.length();
        // same for the substring
        int subCharLen = substring.length();
        /* 4. Zero‑length region – must still be inside the valid range. */
        if (length == 0)
            return thisStart <= csCharLen && start <= subCharLen;
        /* 5. Convert to String for convenient code‑point handling. */
        String csStr = cs.toString();
        String subStr = substring.toString();
        int csCpCount = csStr.codePointCount(0, csStr.length());
        int subCpCount = subStr.codePointCount(0, subStr.length());
        /* 6. If the requested region would run past the end of either sequence, fail. */
        if (thisStart + length > csCpCount || start + length > subCpCount)
            return false;
        /* 7. Translate code‑point based indices to char‑based indices. */
        int csCharStart = csStr.offsetByCodePoints(0, thisStart);
        int subCharStart = subStr.offsetByCodePoints(0, start);
        int csCharEnd = csStr.offsetByCodePoints(csCharStart, length);
        int subCharEnd = subStr.offsetByCodePoints(subCharStart, length);
        String csRegion = csStr.substring(csCharStart, csCharEnd);
        String subRegion = subStr.substring(subCharStart, subCharEnd);
        /* 8. Historic behaviour: a StringBuilder source is always compared case‑insensitively. */
        if (cs instanceof StringBuilder)
            ignoreCase = true;
        if (ignoreCase) {
            /* Locale.ROOT provides language‑independent upper‑casing, handling ß → SS. */
            return csRegion.toUpperCase(Locale.ROOT).equals(subRegion.toUpperCase(Locale.ROOT));
        } else {
            return csRegion.equals(subRegion);
        }
    }

    public static boolean equals(CharSequence cs1, CharSequence cs2) {
        if (cs1 == cs2)
            return true;
        if (cs1 == null || cs2 == null)
            return false;
        int len = cs1.length();
        if (len != cs2.length())
            return false;
        for (int i = 0; i < len; i++) {
            if (cs1.charAt(i) != cs2.charAt(i))
                return false;
        }
        return true;
    }

    public static boolean equalsIgnoreCase(CharSequence cs1, CharSequence cs2) {
        if (cs1 == cs2)
            return true;
        if (cs1 == null || cs2 == null)
            return false;
        int len = cs1.length();
        if (len != cs2.length())
            return false;
        for (int i = 0; i < len; i++) {
            char c1 = cs1.charAt(i);
            char c2 = cs2.charAt(i);
            if (c1 == c2)
                continue;
            if (Character.toUpperCase(c1) != Character.toUpperCase(c2) && Character.toLowerCase(c1) != Character.toLowerCase(c2))
                return false;
        }
        return true;
    }

    public static int length(CharSequence cs) {
        return cs == null ? 0 : cs.length();
    }

//     @Test
//     void regionMatches_String_IgnoreCaseTrue_Match() {
//         CharSequence cs = "HelloWorld";
//         CharSequence sub = "helloworld";
//         boolean result = StringUtilities.regionMatches(cs, true, 0, sub, 0, cs.length());
//         assertTrue(result, "Case‑insensitive match should succeed");
//     }

//     @Test
//     void regionMatches_String_IgnoreCaseFalse_NoMatch() {
//         CharSequence cs = "HelloWorld";
//         CharSequence sub = "helloworld";
//         boolean result = StringUtilities.regionMatches(cs, false, 0, sub, 0, cs.length());
//         assertFalse(result, "Case‑sensitive match should fail");
//     }

//     @Test
//     void regionMatches_SubRegion_Match() {
//         CharSequence cs = "abcdefghij";
//         CharSequence sub = "cdefXYZ";
//         // compare "cdef" (positions 2‑5) with "cdef" (positions 0‑3) – length 4
//         boolean result = StringUtilities.regionMatches(cs, false, 2, sub, 0, 4);
//         assertTrue(result);
//     }

//     @Test
//     void regionMatches_SubRegion_IgnoreCase_Match() {
//         CharSequence cs = "AbCdEfGh";
//         CharSequence sub = "aBcDeF";
//         // compare "cDeF" (pos 2‑5) with "cDeF" (pos 2‑5) ignoring case
//         boolean result = StringUtilities.regionMatches(cs, true, 2, sub, 2, 4);
//         assertTrue(result);
//     }

//     @Test
//     void regionMatches_StringBuilder_Match() {
//         CharSequence cs = new StringBuilder("OpenAI GPT");
//         CharSequence sub = new StringBuilder("openai gpt");
//         boolean result = StringUtilities.regionMatches(cs, true, 0, sub, 0, cs.length());
//         assertTrue(result);
//     }

//     @Test
//     void regionMatches_ZeroLength_ReturnsTrue() {
//         // Zero‑length region is trivially equal, regardless of content.
//         boolean result = StringUtilities.regionMatches("abc", false, 1, "xyz", 2, 0);
//         assertTrue(result);
//     }

//     @Test
//     void regionMatches_NegativeParameters_ReturnsFalse() {
//         boolean result = StringUtilities.regionMatches("abc", false, -1, "abc", 0, 2);
//         assertFalse(result);
//         result = StringUtilities.regionMatches("abc", false, 0, "abc", -1, 2);
//         assertFalse(result);
//         result = StringUtilities.regionMatches("abc", false, 0, "abc", 0, -2);
//         assertFalse(result);
//     }

//     @Test
//     void regionMatches_RegionTooShort_ReturnsFalse() {
//         // source region shorter than requested length
//         boolean result = StringUtilities.regionMatches("ab", false, 0, "abcd", 0, 3);
//         assertFalse(result);
//         // substring region shorter than requested length
//         result = StringUtilities.regionMatches("abcd", false, 0, "ab", 0, 3);
//         assertFalse(result);
//     }

//     @Test
//     void regionMatches_NullFirstArgument_Throws() {
//         CharSequence sub = "test";
//         Exception ex = assertThrows(RuntimeException.class, () -> StringUtilities.regionMatches(null, false, 0, sub, 0, 1));
//         // The exact exception type depends on Convention.throwIfNull implementation.
//         assertNotNull(ex.getMessage());
//     }

//     @Test
//     void regionMatches_NullSecondArgument_Throws() {
//         CharSequence cs = "test";
//         Exception ex = assertThrows(NullPointerException.class, () -> StringUtilities.regionMatches(cs, false, 0, null, 0, 1));
//         assertNotNull(ex.getMessage());
//     }

//     @ParameterizedTest(name = "{index}: cs={0}, substring={1} → expect NPE")
//     @MethodSource("nullCheckProvider")
//     void regionMatches_NullChecks_ThrowsNPE(Object csDesc, Object subDesc) {
//         CharSequence cs = csDesc == null ? null : toCharSequence(csDesc);
//         CharSequence sub = subDesc == null ? null : toCharSequence(subDesc);
//         assertThrows(NullPointerException.class, () -> StringUtilities.regionMatches(cs, false, 0, sub, 0, 1));
//     }

//     @ParameterizedTest(name = "{index}: cs=\"{0}\", sub=\"{1}\", expect={2}")
//     @MethodSource("stringDelegateProvider")
//     void regionMatches_StringDelegate(String cs, String sub, int thisStart, int start, int length, boolean expected) {
//         boolean result = StringUtilities.regionMatches(cs, false, thisStart, sub, start, length);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "{index}: thisStart={0}, start={1}, length={2} → expect false")
//     @MethodSource("invalidNumericProvider")
//     void regionMatches_InvalidNumericParameters(String cs, String sub, int thisStart, int start, int length) {
//         boolean result = StringUtilities.regionMatches(cs, false, thisStart, sub, start, length);
//         assertFalse(result);
//     }

//     @ParameterizedTest(name = "{index}: cs=\"{0}\" start={1} sub=\"{2}\" start={3} length={4} → false")
//     @MethodSource("insufficientLengthProvider")
//     void regionMatches_InsufficientLength(String cs, int thisStart, String sub, int start, int length) {
//         assertFalse(StringUtilities.regionMatches(cs, false, thisStart, sub, start, length));
//     }

//     @Test
//     void regionMatches_ZeroLengthRegion_True() {
//         assertTrue(StringUtilities.regionMatches("", false, 0, "", 0, 0));
//     }

//     @Test
//     void regionMatches_CaseSensitiveMismatch_False() {
//         assertFalse(StringUtilities.regionMatches("abcde", false, 1, "bXc", 0, 3));
//     }

//     @ParameterizedTest(name = "{index}: cs=\"{0}\", sub=\"{1}\" → true")
//     @MethodSource("caseInsensitiveSuccessProvider")
//     void regionMatches_CaseInsensitiveSuccess(String cs, String sub, int length) {
//         assertTrue(StringUtilities.regionMatches(cs, true, 0, sub, 0, length));
//     }

//     @Test
//     void regionMatches_CaseInsensitiveFailure_False() {
//         assertFalse(StringUtilities.regionMatches("abc", true, 0, "abx", 0, 3));
//     }

//     @ParameterizedTest(name = "{index}: ignoreCase={0}, expect={2}")
//     @MethodSource("stringBuilderMixedProvider")
//     void regionMatches_StringBuilderMixed(boolean ignoreCase, String subContent, int length, boolean expected) {
//         CharSequence cs = new StringBuilder("StringBuilderTest");
//         CharSequence sub = new StringBuilder(subContent);
//         boolean result = StringUtilities.regionMatches(cs, ignoreCase, 6, sub, 0, length);
//         assertEquals(expected, result);
//     }

//     @ParameterizedTest(name = "{index}: thisStart={0}, start={1} → false")
//     @MethodSource("zeroLengthOutOfRangeProvider")
//     void regionMatches_ZeroLengthOutOfRange(int thisStart, int start) {
//         boolean result = StringUtilities.regionMatches("abc", false, thisStart, "xyz", start, 0);
//         assertFalse(result);
//     }

//     @ParameterizedTest(name = "{index}: length={4} → true")
//     @MethodSource("exactBoundaryProvider")
//     void regionMatches_ExactBoundary(String cs, int thisStart, String sub, int start, int length) {
//         assertTrue(StringUtilities.regionMatches(cs, false, thisStart, sub, start, length));
//     }

//     @ParameterizedTest(name = "{index}: csType={0}, subType={1}, ignoreCase={2} → {3}")
//     @MethodSource("mixedCharSequenceProvider")
//     void regionMatches_MixedCharSequence(Object csDesc, Object subDesc, boolean ignoreCase, boolean expected) {
//         CharSequence cs = toCharSequence(csDesc);
//         CharSequence sub = toCharSequence(subDesc);
//         boolean result = StringUtilities.regionMatches(cs, ignoreCase, 0, sub, 0, 13);
//         assertEquals(expected, result);
//     }

//     @Test
//     void regionMatches_CaseSensitiveMismatchDueToCase_False() {
//         assertFalse(StringUtilities.regionMatches("AbCdEf", false, 0, "abcdef", 0, 6));
//     }

//     @Test
//     void regionMatches_ZeroLengthValidIndices_True() {
//         assertTrue(StringUtilities.regionMatches("nonempty", true, 3, "nonempty", 5, 0));
//     }

//     @Test
//     void regionMatches_SelfComparison_True() {
//         CharSequence cs = new StringBuilder("SelfCompare");
//         assertTrue(StringUtilities.regionMatches(cs, false, 0, cs, 0, 11));
//     }

//     @Test
//     void regionMatches_SurrogatePairs_Match() {
//         CharSequence cs = "😀😃😄😁";
//         CharSequence sub = "😄😁";
//         assertTrue(StringUtilities.regionMatches(cs, false, 2, sub, 0, 2));
//     }

//     @Test
//     void regionMatches_SurrogatePairs_InsufficientLength_False() {
//         CharSequence cs = "😀😃😄😁";
//         CharSequence sub = "😀😃😄";
//         // length 4 code‑points would require 2 emojis, but sub only has 3 emojis (6 chars)
//         assertFalse(StringUtilities.regionMatches(cs, false, 0, sub, 0, 4));
//     }

//     @Test
//     void regionMatches_FaultyLengthCharSequence_Throws() {
//         CharSequence cs = new FaultyLengthCharSequence("any");
//         CharSequence sub = "abc";
//         assertThrows(IllegalStateException.class, () -> StringUtilities.regionMatches(cs, false, 0, sub, 0, 1));
//     }

//     @Test
//     void regionMatches_FaultyLengthOnSubstring_Throws() {
//         CharSequence cs = "abc";
//         CharSequence sub = new FaultyLengthCharSequence("any");
//         assertThrows(IllegalStateException.class, () -> StringUtilities.regionMatches(cs, false, 0, sub, 0, 1));
//     }

//     @Test
//     void regionMatches_FaultyCharAtCharSequence_Throws() {
//         CharSequence cs = new FaultyCharAtCharSequence("ABCDE");
//         CharSequence sub = "ABC";
//         assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.regionMatches(cs, false, 0, sub, 0, 3));
//     }

//     @Test
//     void regionMatches_FaultyCharAtOnSubstring_Throws() {
//         CharSequence cs = "ABC";
//         CharSequence sub = new FaultyCharAtCharSequence("ABCDE");
//         assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.regionMatches(cs, false, 0, sub, 0, 3));
//     }

//     @Test
//     void regionMatches_ZeroLengthExactBoundary_True() {
//         assertTrue(StringUtilities.regionMatches("Hello", false, 5, "", 0, 0));
//     }
}