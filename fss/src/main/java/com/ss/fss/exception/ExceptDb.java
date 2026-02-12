/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.ss.fss.exception;

import org.springframework.beans.factory.annotation.Value;

public class ExceptDb extends Except4Support
{
    private static final String MEG_DB_ERROR = "Ошибка базы данных";
    @Value("${spring.datasource.url}")
    private String host;
    @Value("${spring.datasource.username}")
    private String username;

    private ExceptDb(String errorCode, String message, String extendedMessage, Throwable cause) {
        super(errorCode, message, extendedMessage, cause);
    }
    public ExceptDb(String errorCode, String extendedMessage, Throwable cause) {
        this(errorCode, MEG_DB_ERROR, extendedMessage, cause);
    }

    @Override
    public String getMessage4Support() 
    {
        return super.getMessage4Support() + String.format(" Host: %s username: %s", host, username);
    }
}
