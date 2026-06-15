package com.lek.tasktracker.exception;
//Behet throw tek serviset
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message){
        super(message);
    }
}
