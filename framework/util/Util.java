package framework.util;

import java.util.List;
import java.util.ArrayList;
import java.net.URL;
import java.io.File;
import java.util.Map;
import java.util.Enumeration;
import java.util.jar.JarFile;
import java.util.jar.JarEntry;
import java.lang.reflect.Method;
import framework.annotation.UrlMapping;
import framework.excecption.DuplicateUrlMappingException;

import java.lang.annotation.Annotation;


public class Util {
    public static void getClassAnnotation(List<String> packages, Map<UrlMethod, MethodClassMapping> urlMappings, Class<? extends Annotation> annotation) {
        List<Class<?>> clazz = new ArrayList<>();
        for (String packageName : packages) {
            clazz.addAll(getClassesInPackage(packageName));
        }

        List<Class<?>> result = new ArrayList<>();
        for (Class<?> c : clazz) {
            if (c.isAnnotationPresent(annotation)) {
                result.add(c);
                for (Method method : c.getDeclaredMethods()) {
                    if (method.isAnnotationPresent(UrlMapping.class)) {
                        UrlMapping urlMapping = method.getAnnotation(UrlMapping.class);
                        String url = urlMapping.url();
                        String httpMethod = urlMapping.method();
                        UrlMethod key = new UrlMethod(url, httpMethod);
                        if (urlMappings.containsKey(key)) {
                            throw new DuplicateUrlMappingException(url, httpMethod);
                        }
                        
                        MethodClassMapping mapping = new MethodClassMapping(c, method);
                        urlMappings.put(key, mapping);
                    }
                }
            }
        }
    }

    private static List<Class<?>> getClassesInPackage(String packageName) {
        List<Class<?>> clazz = new ArrayList<>();
        String path = packageName.replace('.', '/');
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        
        try {
            Enumeration<URL> resources = classLoader.getResources(path);
            while (resources.hasMoreElements()) {
                URL resource = resources.nextElement();
                String protocol = resource.getProtocol();
                
                if (protocol.equals("file")) {
                    File directory = new File(resource.getFile());
                    if (directory.exists()) {
                        for (String file : directory.list()) {
                            if (file.endsWith(".class")) {
                                String className = packageName + '.' + file.substring(0, file.length() - 6);
                                try {
                                    clazz.add(Class.forName(className, true, classLoader));
                                } catch (ClassNotFoundException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                } else if (protocol.equals("jar")) {
                    String jarPath = resource.getPath();
                    String jarFile = jarPath.substring(5, jarPath.indexOf("!"));
                    try (JarFile jar = new JarFile(jarFile)) {
                        Enumeration<JarEntry> entries = jar.entries();
                        while (entries.hasMoreElements()) {
                            String name = entries.nextElement().getName();
                            if (name.startsWith(path + "/") && name.endsWith(".class")) {
                                String className = name.replace('/', '.').substring(0, name.length() - 6);
                                try {
                                    clazz.add(Class.forName(className, true, classLoader));
                                } catch (ClassNotFoundException e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return clazz;
    }
}
