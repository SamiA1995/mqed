package base;

import java.sql.SQLException;
import java.util.ArrayList;

public class InitializeQueueManagers {
	public static String[][] initializeQueueManagers() throws SQLException {
		String[][] queue_managers = new String[1][2];
		ArrayList<String> queries = new ArrayList<String>();
		queries.add("SELECT name FROM queue_manager");
		ArrayList<String> search_result = PostgresqlConnector.runSelectQueries(queries);
		for(int i = 0; i < 1/*search_result.size()*/; i++) {
			queue_managers[i][0] = Integer.toString(i+1);
			queue_managers[i][1] = search_result.get(i);
		}
		
		return queue_managers;
	}
}
