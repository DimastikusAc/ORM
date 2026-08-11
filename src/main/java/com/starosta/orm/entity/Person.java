package com.starosta.orm.entity;
import com.starosta.orm.annotation.Table;
import com.starosta.orm.annotation.Column;

@Table
public class Person {
    @Column
    private Long id;

    @Column(name = "person_name")
    private String name;

    @Column(name = "person_salary")
    private double salary;

    public Person(Long id, String name, double salary){
        this.id = id;
        this.name = name;
        this.salary = salary;
    }
}
