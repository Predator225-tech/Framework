package annotation;

import java.lang.reflect.Method;

public class ControllerMapping {
    private Class<?> controllerClass;
    private Method method;
    private String url;

    public ControllerMapping(Class<?> controllerClass, Method method, String url) {
        this.controllerClass = controllerClass;
        this.method = method;
        this.url = url;
    }

    public Class<?> getControllerClass() {
        return controllerClass;
    }

    public Method getMethod() {
        return method;
    }

    public String getUrl() {
        return url;
    }

    public String getMethodName() {
        return method.getName();
    }

    @Override
    public String toString() {
        return url + " -> " + controllerClass.getName() + "#" + method.getName();
    }
}