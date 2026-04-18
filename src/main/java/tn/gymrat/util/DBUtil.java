package tn.gymrat.util;

import tn.gymrat.dao.SingletonConnection;

import java.sql.Connection;


public final class DBUtil {
    private DBUtil() {}

    public static Connection getConnection() {
        return SingletonConnection.getInstance();
    }
}
