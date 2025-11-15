package com.clouddrive.app.test;

import org.springframework.beans.factory.annotation.Value;

import java.sql.Connection;
import java.sql.DriverManager;

public class TestRDSConnection {


    private static String url = "";//your datasource url

    private static String username = "";//your datasource username

    private static String password = "";//your datasource password

    public static void main(String[] args){
        System.out.println(url+" "+ username+" "+ password);

        try{
            Connection connection = DriverManager.getConnection(url, username, password);
            System.out.println("Connected to database successfully");
            connection.close();
        }catch(Exception e){
            System.out.println("Error connecting to db: "+ e.getMessage());
        }

    }

}
