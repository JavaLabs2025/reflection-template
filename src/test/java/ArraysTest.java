import org.example.generator.Generator;
import org.example.generator.GenerationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Array;

import static org.junit.jupiter.api.Assertions.*;
//тесты сгенерированы

class ArraysTest {

    private final Generator generator = new Generator();

    // ---------- одномерные массивы примитивов ----------

    @Test
    void intArray_returnsIntArray() throws Exception {
        Object result = generator.generateValueOfType(int[].class);
        assertInstanceOf(int[].class, result);
    }

    @Test
    void longArray_returnsLongArray() throws Exception {
        Object result = generator.generateValueOfType(long[].class);
        assertInstanceOf(long[].class, result);
    }

    @Test
    void doubleArray_returnsDoubleArray() throws Exception {
        Object result = generator.generateValueOfType(double[].class);
        assertInstanceOf(double[].class, result);
    }

    @Test
    void floatArray_returnsFloatArray() throws Exception {
        Object result = generator.generateValueOfType(float[].class);
        assertInstanceOf(float[].class, result);
    }

    @Test
    void booleanArray_returnsBooleanArray() throws Exception {
        Object result = generator.generateValueOfType(boolean[].class);
        assertInstanceOf(boolean[].class, result);
    }

    @Test
    void charArray_returnsCharArray() throws Exception {
        Object result = generator.generateValueOfType(char[].class);
        assertInstanceOf(char[].class, result);
    }

    @Test
    void byteArray_returnsByteArray() throws Exception {
        Object result = generator.generateValueOfType(byte[].class);
        assertInstanceOf(byte[].class, result);
    }

    @Test
    void shortArray_returnsShortArray() throws Exception {
        Object result = generator.generateValueOfType(short[].class);
        assertInstanceOf(short[].class, result);
    }

    // ---------- одномерные массивы обёрток и String ----------

    @Test
    void integerArray_returnsIntegerArray() throws Exception {
        Object result = generator.generateValueOfType(Integer[].class);
        assertInstanceOf(Integer[].class, result);
    }

    @Test
    void stringArray_returnsStringArray() throws Exception {
        Object result = generator.generateValueOfType(String[].class);
        assertInstanceOf(String[].class, result);
    }

    // ---------- свойства массива: непустой, элементы не null ----------

    @ParameterizedTest
    @ValueSource(classes = {
            int[].class, long[].class, double[].class, float[].class,
            boolean[].class, char[].class, byte[].class, short[].class,
            Integer[].class, String[].class
    })
    void array_isNonEmpty(Class<?> arrayClass) throws Exception {
        Object array = generator.generateValueOfType(arrayClass);
        int length = Array.getLength(array);
        assertTrue(length >= 1, "array must be non-empty, but length was " + length);
    }

    @ParameterizedTest
    @ValueSource(classes = {Integer[].class, String[].class})
    void objectArray_elementsAreNotNull(Class<?> arrayClass) throws Exception {
        Object array = generator.generateValueOfType(arrayClass);
        int length = Array.getLength(array);
        for (int i = 0; i < length; i++) {
            assertNotNull(Array.get(array, i), "element at index " + i + " must not be null");
        }
    }

    // ---------- двумерный массив ----------

    @Test
    void int2dArray_returnsInt2dArray() throws Exception {
        Object result = generator.generateValueOfType(int[][].class);
        assertInstanceOf(int[][].class, result);
    }

    @Test
    void int2dArray_isNonEmptyAndRowsAreNonEmpty() throws Exception {
        int[][] result = (int[][]) generator.generateValueOfType(int[][].class);
        assertTrue(result.length >= 1, "outer array must be non-empty");
        for (int i = 0; i < result.length; i++) {
            assertNotNull(result[i], "row " + i + " must not be null");
            assertTrue(result[i].length >= 1, "row " + i + " must be non-empty");
        }
    }

    @Test
    void string2dArray_returnsString2dArray() throws Exception {
        Object result = generator.generateValueOfType(String[][].class);
        assertInstanceOf(String[][].class, result);
    }

    @Test
    void string2dArray_elementsAreNotNull() throws Exception {
        String[][] result = (String[][]) generator.generateValueOfType(String[][].class);
        assertTrue(result.length >= 1, "outer array must be non-empty");
        for (int i = 0; i < result.length; i++) {
            assertNotNull(result[i], "row " + i + " must not be null");
            assertTrue(result[i].length >= 1, "row " + i + " must be non-empty");
            for (int j = 0; j < result[i].length; j++) {
                assertNotNull(result[i][j], "element [" + i + "][" + j + "] must not be null");
            }
        }
    }

    // ---------- случайность: массив не константный ----------

    @ParameterizedTest
    @ValueSource(classes = {int[].class, long[].class, double[].class})
    void arrayGeneration_producesDifferentArrays(Class<?> arrayClass) throws Exception {
        Object first = generator.generateValueOfType(arrayClass);
        boolean allSame = true;
        for (int i = 0; i < 50; i++) {
            Object next = generator.generateValueOfType(arrayClass);
            if (!deepEquals(first, next)) {
                allSame = false;
                break;
            }
        }
        assertFalse(allSame, "Generator seems to return constant array for " + arrayClass);
    }

    // ---------- глубина рекурсии ----------

    /**
     * Массив массивов ... (глубже MAX_DEPTH) должен привести к GenerationException,
     * а не к StackOverflowError.
     * MAX_DEPTH = 10; int[][][][][][][][][][][] — 11 измерений.
     */
    @Test
    void tooDeepArray_throwsGenerationException() {
        // 11-мерный массив: int[][][][][][][][][][][]
        Class<?> deep = int[].class;
        for (int i = 0; i < 10; i++) {
            deep = Array.newInstance(deep, 0).getClass();
        }
        Class<?> finalDeep = deep;
        assertThrows(GenerationException.class,
                () -> generator.generateValueOfType(finalDeep));
    }

    private static boolean deepEquals(Object a, Object b) {
        if (a instanceof Object[] && b instanceof Object[]) {
            return java.util.Arrays.deepEquals((Object[]) a, (Object[]) b);
        }
        if (a instanceof int[] && b instanceof int[]) {
            return java.util.Arrays.equals((int[]) a, (int[]) b);
        }
        if (a instanceof long[] && b instanceof long[]) {
            return java.util.Arrays.equals((long[]) a, (long[]) b);
        }
        if (a instanceof double[] && b instanceof double[]) {
            return java.util.Arrays.equals((double[]) a, (double[]) b);
        }
        return java.util.Objects.equals(a, b);
    }
}