package tn.gymrat.dao;

import tn.gymrat.exception.DataAccessException;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public class SingletonConnection {
	
	private static Connection connection;
	
	private SingletonConnection()
	{
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			connection=DriverManager
					.getConnection("jdbc:mysql://localhost:3306/gymdesk","root","");
		} catch (ClassNotFoundException e) {
						e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}
  public static Connection getInstance()
  {
	  if(connection==null)
		  new SingletonConnection();
	  return connection;
  }
  public static void close() {
        if (connection != null) {
            try { connection.close(); } catch (SQLException ignored) { }
        }
    }
}
