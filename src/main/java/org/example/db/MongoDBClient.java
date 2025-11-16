package org.example.db;

import com.mongodb.ConnectionString;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;


public class MongoDBClient {
    private static MongoDBClient instance;
    private final MongoClient client;
    private final MongoDatabase database;


    private MongoDBClient() {
// Default connection string - adjust as needed
        String uri = System.getProperty("mongodb.uri", "mongodb://localhost:27017");
        String dbName = System.getProperty("mongodb.db", "grh_db");
        ConnectionString connString = new ConnectionString(uri);
        client = MongoClients.create(connString);
        database = client.getDatabase(dbName);
    }


    public static synchronized MongoDBClient getInstance() {
        if (instance == null) instance = new MongoDBClient();
        return instance;
    }


    public MongoDatabase getDatabase() {
        return database;
    }


    public void close() {
        client.close();
    }
}