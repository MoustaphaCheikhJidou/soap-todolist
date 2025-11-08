package com.example.soaptodolist.todo;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GetTodosRequest")
@XmlRootElement(name = "getTodosRequest", namespace = "http://example.com/soaptodolist/todo")
public class GetTodosRequest {
}
