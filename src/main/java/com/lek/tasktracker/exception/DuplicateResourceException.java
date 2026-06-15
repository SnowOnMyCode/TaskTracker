package com.lek.tasktracker.exception;
//Behet throw tek serviset
public class DuplicateResourceException extends RuntimeException{
    public DuplicateResourceException(String message){
        super(message);
    }
}
