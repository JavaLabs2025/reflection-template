package org.example.generator;

import java.io.IOException;
import java.lang.reflect.*;
import java.net.URISyntaxException;
import java.util.*;
import java.util.function.Supplier;

public class Generator {

    static Random rnd = new Random(42L);
    private int depth = 0;
    private static final int MAX_DEPTH = 10;
    private static final int MAX_ATTEMPTS = 10;
    private static final Map<Class<?>, Supplier<Object>> PRIMITIVE_GENERATORS = Map.ofEntries(
            Map.entry(int.class, () -> rnd.nextInt()),
            Map.entry(Integer.class, () -> rnd.nextInt()),
            Map.entry(long.class, () -> rnd.nextLong()),
            Map.entry(Long.class, () -> rnd.nextLong()),
            Map.entry(double.class, () -> rnd.nextDouble()),
            Map.entry(Double.class, () -> rnd.nextDouble()),
            Map.entry(float.class, () -> rnd.nextFloat()),
            Map.entry(Float.class, () -> rnd.nextFloat()),
            Map.entry(boolean.class, rnd::nextBoolean),
            Map.entry(Boolean.class, rnd::nextBoolean),
            Map.entry(char.class, () -> (char) ('a' + rnd.nextInt(26))),
            Map.entry(Character.class, () -> (char) ('a' + rnd.nextInt(26))),
            Map.entry(byte.class, () -> (byte) rnd.nextInt()),
            Map.entry(Byte.class, () -> (byte) rnd.nextInt()),
            Map.entry(short.class, () -> (short) rnd.nextInt()),
            Map.entry(Short.class, () -> (short) rnd.nextInt())
    );

    private Object generateString(Class<?> clazz) {
        int len = 1 + rnd.nextInt(8);
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) sb.append((char) ('a' + rnd.nextInt(26)));
        return sb.toString();
    }

    private Object generateArray(Class<?> clazz) throws ReflectiveOperationException, GenerationException, IOException, URISyntaxException {
        Class<?> comp = clazz.getComponentType();
        int len = 1 + rnd.nextInt(5);
        Object arr = Array.newInstance(comp, len);
        for (int i = 0; i < len; i++) Array.set(arr, i, generateValueOfType(comp));
        return arr;
    }

    private Object generateEnum(Class<?> clazz) throws GenerationException {
        Object[] e = clazz.getEnumConstants();
        if (e == null || e.length == 0) {
            throw GenerationException.fatal("no enum constants: " + clazz.getName());
        }
        return e[rnd.nextInt(e.length)];
    }

    private Object generateImplementation(Class<?> clazz) throws IOException, ReflectiveOperationException, URISyntaxException, GenerationException{

        String pkg = clazz.getPackageName();
        List imp = ImplementationResolver.findImplementations(clazz, pkg);
        if (imp.isEmpty()) {
            throw GenerationException.fatal("found no implementations for: " + clazz);
        }
        Object type = imp.get(rnd.nextInt(imp.size()));

        return generateValueOfType((Class<?>) type);

    }

    private Object generateValueOfCustomClass(Class<?> clazz) throws ReflectiveOperationException, GenerationException, IOException, URISyntaxException {
        try{
            Constructor<?> con = clazz.getDeclaredConstructor();
            con.setAccessible(true);
            Object obj;
            try {
                obj = con.newInstance();
            } catch (InvocationTargetException e) {
                throw new GenerationException("constructor of " + clazz.getName()
                        + " threw: " + e.getCause(), e.getCause());
            }
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) continue;
                f.setAccessible(true);
                f.set(obj, generateByType(f.getGenericType()));
            }
            return obj;
        } catch (NoSuchMethodException e) {
        Constructor<?>[] all = clazz.getDeclaredConstructors();
            if (all.length == 0) {
                throw GenerationException.fatal("no constructors for " + clazz.getName());
            }

        Constructor<?> chosen = Arrays.stream(all)
                .max(Comparator.comparingInt(Constructor::getParameterCount))
                .orElseThrow();

        Class<?>[] paramTypes = chosen.getParameterTypes();
        Object[] args = new Object[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            args[i] = generateValueOfType(paramTypes[i]);
        }

            chosen.setAccessible(true);
            Object obj;
            try {
                obj = chosen.newInstance(args);
            } catch (InvocationTargetException invocationTargetException) {
                throw new GenerationException("constructor of " + clazz.getName()
                        + " threw: " + invocationTargetException.getCause(), invocationTargetException.getCause());
            }
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) continue;
                f.setAccessible(true);
                f.set(obj, generateByType(f.getGenericType()));
            }
            return obj;

    }
    }
    private Object generateListByType(Type elementType) throws GenerationException, ReflectiveOperationException, IOException, URISyntaxException {
        List<Object> list = new ArrayList<>();
        int n = 1 + rnd.nextInt(4);
        for (int i = 0; i < n; i++) {
            list.add(generateByType(elementType));   // рекурсия по Type
        }
        return list;
    }

    private Object generateList(Class<?> clazz) throws GenerationException, ReflectiveOperationException, IOException, URISyntaxException {
        List<Object> list = new ArrayList<>();
        int n = 1 + rnd.nextInt(4);
        for (int i = 0; i < n; i++) list.add(generateValueOfType(String.class));
        return list;
    }

    private Object generateMapByType(Type keyType, Type valueType) throws GenerationException, ReflectiveOperationException, IOException, URISyntaxException {
        Map<Object, Object> map = new HashMap<>();
        int n = 1 + rnd.nextInt(4);
        for (int i = 0; i < n; i++) {
            map.put(generateByType(keyType), generateByType(valueType));
        }
        return map;
    }
    private Object generateMap(Class<?> clazz) throws GenerationException, ReflectiveOperationException, IOException, URISyntaxException {
        Map<Object, Object> map = new HashMap<>();
        int n = 1 + rnd.nextInt(4);
        for (int i = 0; i < n; i++) {
            map.put(generateValueOfType(String.class), generateValueOfType(Integer.class));
        }
        return map;
    }


    public Object generateValueOfType(Class<?> clazz)
            throws ReflectiveOperationException, GenerationException, IOException, URISyntaxException {

        if (clazz == void.class) {
            throw new IllegalArgumentException("clazz must not be void");
        }

        Validator validator = validatorFor(clazz);

        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            try {
                Object candidate = generateOnce(clazz);
                if (validator == null || validator.isValid(candidate)) {
                    return candidate;
                }

            } catch (GenerationException e) {
                if (e.isFatal()) {
                    throw e;
                }
            }
        }

        throw new GenerationException(
                "could not generate valid " + clazz.getName() + " after " + MAX_ATTEMPTS + " attempts");
    }

    private Object generateByType(Type type) throws ReflectiveOperationException, GenerationException, IOException, URISyntaxException {
        if (type instanceof Class<?> c) {
            return generateValueOfType(c);
        }
        if (type instanceof ParameterizedType pt) {
            Type raw = pt.getRawType();
            if (raw == List.class || raw == ArrayList.class || raw == Collection.class) {
                Type elem = pt.getActualTypeArguments()[0];
                return generateListByType(elem);
            }
            if (raw == Map.class || raw == HashMap.class) {
                Type[] args = pt.getActualTypeArguments();
                return generateMapByType(args[0], args[1]);
            }

            throw GenerationException.fatal("unsupported parameterized type: " + pt);
        }
        if (type instanceof TypeVariable<?>) {

            throw GenerationException.fatal("type variable not supported: " + type);
        }
        if (type instanceof WildcardType) {

            return generateValueOfType(String.class);
        }
        if (type instanceof GenericArrayType) {

            throw GenerationException.fatal("generic array not supported: " + type);
        }
        throw GenerationException.fatal("unsupported type: " + type);
    }

    private Object generateOnce(Class<?> clazz)
            throws ReflectiveOperationException, GenerationException, IOException, URISyntaxException {

        // примитивы и то что принимаем за них
        Supplier<Object> value = PRIMITIVE_GENERATORS.get(clazz);
        if (value != null) {
            return value.get();
        }
        if (clazz == String.class) {
            return generateString(clazz);
        }
        if (clazz.isEnum()) {
            return generateEnum(clazz);
        }

        // ограничение рекурсии
        if (depth >= MAX_DEPTH) {
            throw GenerationException.fatal("max generation depth exceeded for " + clazz.getName());
        }
        depth++;
        try {
            if (clazz.isArray()) {
                return generateArray(clazz);
            }
            if (List.class.isAssignableFrom(clazz)) return generateList(clazz);
            if (Map.class.isAssignableFrom(clazz)) return generateMap(clazz);
            if (Modifier.isAbstract(clazz.getModifiers()) || Modifier.isInterface(clazz.getModifiers())) {
                return generateImplementation(clazz);
            }

            return generateValueOfCustomClass(clazz);
        } finally {
            depth--;
        }
    }
    private Validator validatorFor(Class<?> clazz) throws GenerationException {

        Generatable g = clazz.getAnnotation(Generatable.class);

        if (g == null) {
            for (Constructor<?> c : clazz.getDeclaredConstructors()) {
                g = c.getAnnotation(Generatable.class);
                if (g != null) break;
            }
        }
        if (g == null || g.validator() == Validator.class) {
            return null;
        }
        try {
            return g.validator().getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw GenerationException.fatal("cannot instantiate validator " + g.validator().getName(), e);
        }
    }
}