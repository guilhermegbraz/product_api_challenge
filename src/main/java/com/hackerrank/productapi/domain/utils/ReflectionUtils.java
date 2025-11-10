package com.hackerrank.productapi.domain.utils;

import java.beans.IntrospectionException;
import java.beans.Introspector;
import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;

public class ReflectionUtils {
    public static String getStringValueByAttributeName(Object object, String attributeName) {
        try {
            for (PropertyDescriptor pd : Introspector.getBeanInfo(object.getClass()).getPropertyDescriptors()) {
                if (pd.getName().equals(attributeName)) {
                    Object value = pd.getReadMethod().invoke(object);
                    return value == null ? null : value.toString();
                }
            }
            return null;
        } catch (IntrospectionException | InvocationTargetException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
