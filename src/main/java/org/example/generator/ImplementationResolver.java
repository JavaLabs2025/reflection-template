package org.example.generator;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

public class ImplementationResolver {
    public static <T> List<Class<? extends T>> findImplementations(Class<T> interfaceClass, String packageName) throws IOException, ClassNotFoundException, URISyntaxException {
        List<Class<? extends T>> implementations = new ArrayList<>();

        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        String path = packageName.replace('.', '/'); // Convert package to resource path

        Enumeration<URL> resources = classLoader.getResources(path);
        while (resources.hasMoreElements()) {
            URL resourceUrl = resources.nextElement();
            File resourceFile = new File(resourceUrl.toURI());

            // Scan directory (skip JARs for simplicity)
            if (resourceFile.isDirectory()) {
                scanDirectory(resourceFile, packageName, interfaceClass, implementations, classLoader);
            }
        }
        
        return implementations;
    }

    private static <T> void scanDirectory(
            File directory, String packageName, Class<T> interfaceClass, List<Class<? extends T>> implementations, ClassLoader classLoader)
            throws ClassNotFoundException, LinkageError {

        File[] files = directory.listFiles();
        if (files == null) return;

        for (File file : files) {
            if (file.isDirectory()) {
                // Recursively scan subdirectories
                scanDirectory(file, packageName + "." + file.getName(), interfaceClass, implementations, classLoader);
            } else if (file.getName().endsWith(".class")) {
                // Extract class name (remove .class suffix)
                String className = packageName + "." + file.getName().replace(".class", "");
                //Class<?> clazz = Class.forName(className);
                Class<?> clazz = Class.forName(className, false, classLoader);
                // Check if the class implements the interface and is not abstract
                if (clazz.isMemberClass() && !Modifier.isStatic(clazz.getModifiers())) continue;
                if (clazz.isAnonymousClass() || clazz.isLocalClass()) continue;
                if (interfaceClass.isAssignableFrom(clazz) && !clazz.isInterface() && !Modifier.isAbstract(clazz.getModifiers())) {
                    implementations.add((Class<? extends T>) clazz);
                }
            }
        }
    }
}
