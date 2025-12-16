package com.example.moneytransfer.config;

import com.example.moneytransfer.repository.*;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import java.sql.Connection;
import java.sql.DriverManager;

public class AppConfig {
    public enum RepoType { POSTGRES, MONGO }

    public static final String PG_URL  = "jdbc:postgresql://localhost:5432/ict_money_transfer";
    public static final String PG_USER = "postgres";
    public static final String PG_PASS = "anafin2005";

    public static final String MONGO_URL = "mongodb://localhost:27017";
    public static final String MONGO_DB  = "ict_money_transfer";

    public static Connection postgresConn;
    public static MongoClient mongoClient;

    public static MoneyTransferRepository createRepository(RepoType type) {
        try {
            return switch (type) {
                case POSTGRES -> {
                    if (postgresConn == null || postgresConn.isClosed()) {
                        postgresConn = DriverManager.getConnection(PG_URL, PG_USER, PG_PASS);
                    }
                    yield new PostgresMoneyTransferRepository(postgresConn);
                }
                case MONGO -> {
                    if (mongoClient == null) {
                        mongoClient = MongoClients.create(MONGO_URL);
                    }
                    MongoDatabase db = mongoClient.getDatabase(MONGO_DB);
                    yield new MongoMoneyTransferRepository(db);
                }
            };
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
