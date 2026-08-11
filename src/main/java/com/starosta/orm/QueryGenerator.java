package com.starosta.orm;

import java.io.Serializable;

public interface QueryGenerator {

    String findAll(Class<?> clazz);

    //заимплементировать эти методы 02:21:00, тесты...

    String findById(Class<?> clazz, Serializable id);

    String deleteById(Class<?> clazz, Serializable id);

    String insert(Object value) throws IllegalAccessException; //deleteById

    String update(Object value) throws IllegalAccessException;


}
