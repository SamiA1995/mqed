package base;

import java.sql.SQLException;
import java.util.ArrayList;

public class ReadMQ {
	public static void main(String[] args) throws SQLException {
		ReadMQSC.readMQSC(); 
		
//		ArrayList<String> messages = new ArrayList();
//		messages.add("SELECT * FROM object_search");
//		ArrayList<String> messages_result = PostgresqlConnector.runObjectSearchSelectQueries(messages);
//		for(int i = 0; i < messages_result.size(); i++) {
//			System.out.println(messages_result.get(i));
//		}
	}
}