package base;

import java.sql.SQLException;
import java.util.ArrayList;

public class InitializeQueueManagers {
	public static String[][] initializeQueueManagers() throws SQLException {
		String[][] queue_managers = new String[10][2];
		ArrayList<String> queries = new ArrayList<String>();
		queries.add("SELECT id FROM queue_manager");
		ArrayList<String> search_result = PostgresqlConnector.runSelectQueries(queries);
		for(int i = 0; i < /*search_result.size()*/10; i++) {
			queue_managers[i][0] = search_result.get(i);
		}
		queries.clear();
		queries.add("SELECT name FROM queue_manager");
		search_result.clear();
		search_result = PostgresqlConnector.runSelectQueries(queries);
		for(int i = 0; i < /*search_result.size()*/10; i++) {
			queue_managers[i][1] = search_result.get(i);
		}
		
		return queue_managers;
	}
}
