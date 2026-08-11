package com.starosta.orm.entity;

import com.starosta.orm.QueryGenerator;
import com.starosta.orm.annotation.Column;
import com.starosta.orm.annotation.Table;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.StringJoiner;

public class DefaultQueryGenerator implements QueryGenerator {

    //SELECT id, person_name, person_salary FROM Person -> без ";"
    private String buildSelectQuery(Class<?> clazz){ //передаем класс Person из тестов

        // Проверяем, есть ли у переданного класса аннотация @Table
        Table tableAnnotation = clazz.getAnnotation(Table.class);

        //если аннотации нет -> исключение и прерывание
        if(tableAnnotation == null){
            throw new IllegalArgumentException("Class is not ORM entity");
        }

        // если в аннотации name = "" -> в tableName запишем имя класса (Person), если нет -> само значение name()
        String tableName = tableAnnotation.name().isEmpty() ? clazz.getSimpleName() : tableAnnotation.name();

        //собирает имена колонок через ", " в строку, необходимую нам ->  SELECT id, person_name, person_salary FROM Person
        StringJoiner columnNames = new StringJoiner(", ");

        //
        StringBuilder query = new StringBuilder("SELECT ");

        //бежим (цикл) по массиву полей в классе (не само поле, а его описание -> объект)
        for (Field declaredField : clazz.getDeclaredFields()) {

            //имеет ли поле класса Person аннотацию @Column?
            Column columnAnnotation = declaredField.getAnnotation(Column.class);

            if(columnAnnotation != null){
                //Если в @Column не указано имя, используем имя самого Java-поля.
                String columnName = columnAnnotation.name().isEmpty() ? declaredField.getName() : columnAnnotation.name();

                //добавляем каждое поле в нужную строку, получится ->  //SELECT id, person_name, person_salary
                columnNames.add(columnName);
            }
        }
        //соединяем все в нужную строку
        query.append(columnNames);
        query.append(" FROM ");
        query.append(tableName);

        return query.toString();
    }

    //SELECT id, person_name, person_salary FROM Person;
    @Override
    public String findAll(Class<?> clazz) {

        String query = buildSelectQuery(clazz);

        return query + ";";
    }

    //SELECT id, person_name, person_salary FROM Person WHERE id = 5;
    @Override
    public String findById(Class<?> clazz, Serializable id) {
        StringBuilder queryById = new StringBuilder(buildSelectQuery(clazz));
        queryById.append(" WHERE id = ");
        queryById.append(id);
        queryById.append(";");
        return queryById.toString();
    }

    //DELETE FROM Person WHERE id = 5;
    @Override
    public String deleteById(Class<?> clazz, Serializable id) {
        Table tableAnnotation = clazz.getAnnotation(Table.class);
        if(tableAnnotation == null){
            throw new IllegalArgumentException("Class is not ORM entity");
        }
        String tableName = tableAnnotation.name().isEmpty() ? clazz.getSimpleName() : tableAnnotation.name();
        StringBuilder deleteQuery = new StringBuilder("DELETE FROM ");
        deleteQuery.append(tableName);
        deleteQuery.append(" WHERE id = ");
        deleteQuery.append(id);
        deleteQuery.append(";");
        return deleteQuery.toString();
    }

    //INSERT INTO Person (id, person_name, person_salary) VALUES (6, 'Den', 5000.0);
    @Override
    public String insert(Object value) throws IllegalAccessException {
        // Получаем класс переданного объекта
        Class <?> clazz = value.getClass();

        // Проверяем, есть ли у переданного класса аннотация @Table. Если есть используем имя name()
        Table tableAnnotation = clazz.getAnnotation(Table.class);
        if(tableAnnotation == null){
            throw new IllegalArgumentException("Class is not ORM entity");
        }
        String tableName = tableAnnotation.name().isEmpty() ? clazz.getSimpleName() : tableAnnotation.name();

        //Собираем список колонок и список значений в строку. 1 - имена полей/колонок, 2 - их значения
        StringJoiner columnsNames = new StringJoiner(", ", " (", ") ");
        StringJoiner valuesOfColumns = new StringJoiner(", ", "(", ")");

        // бежим (цикл) по массиву полей в классе (не само поле, а его описание -> объект)
        for (Field declaredField : clazz.getDeclaredFields()) {
            declaredField.setAccessible(true);

            //имеет ли поле класса Person аннотацию @Column?
            Column columnAnnotation = declaredField.getAnnotation(Column.class);


            //добавляем имя поля в наш запрос StringJoiner columnsNames
            if (columnAnnotation != null) {
                String columnName = columnAnnotation.name().isEmpty() ? declaredField.getName() : columnAnnotation.name();
                columnsNames.add(columnName);
            }

            //Получаем тип текущего поля (String, Long, int и т.д.)
            Class<?> columnType = declaredField.getType();

            //Добавляем значение текущего поля в список VALUES StringJoiner valuesOfColumns
            String columnValue = declaredField.get(value).toString();
            if(columnType != String.class){
                valuesOfColumns.add(columnValue);
            } else {
                columnValue = "'" + columnValue + "'"; // в SQL текст храниться в одинарных кавычках
                valuesOfColumns.add(columnValue);
            }

        }

        StringBuilder query = new StringBuilder("INSERT INTO ");
        query.append(tableName);
        query.append(columnsNames);
        query.append("VALUES ");
        query.append(valuesOfColumns);
        query.append(";");


        return query.toString();
    }

    //UPDATE Person SET person_name = 'Anton', person_salary = 3000.0 WHERE id = 5;
    @Override
    public String update(Object value) throws IllegalAccessException {
        String id ="";
        Class <?> clazz = value.getClass();
        Table tableAnnotation = clazz.getAnnotation(Table.class);
        if(tableAnnotation == null){
            throw new IllegalArgumentException("Class is not ORM entity");
        }

        String tableName = tableAnnotation.name().isEmpty() ? clazz.getSimpleName() : tableAnnotation.name();

        StringJoiner columnsNamesValues = new StringJoiner(", ");

        StringBuilder query = new StringBuilder("UPDATE ");
        query.append(tableName);
        query.append(" SET ");


        for(Field declaredField : clazz.getDeclaredFields()){

            declaredField.setAccessible(true);

            Column columnAnnotation = declaredField.getAnnotation(Column.class);
            if(columnAnnotation != null) {
                String columnName = columnAnnotation.name().isEmpty() ? declaredField.getName() : columnAnnotation.name();

                String columnValue = declaredField.get(value).toString();
                Class<?> columnType = declaredField.getType();

                if(columnName.equals("id")){
                    id = columnValue;
                } else {
                    StringBuilder columnQuery = new StringBuilder();
                    columnQuery.append(columnName);
                    columnQuery.append(" = ");
                    if (columnType == String.class) {
                        columnQuery.append("'");
                        columnQuery.append(columnValue);
                        columnQuery.append("'");
                    } else {
                        columnQuery.append(columnValue);
                    }
                    columnsNamesValues.add(columnQuery);
                }
            }
        }
        query.append(columnsNamesValues);
        query.append(" WHERE id = ");
        query.append(id);
        query.append(";");
        return query.toString();
    }
}