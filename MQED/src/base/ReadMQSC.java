package base;

import java.io.File;
import java.io.FileNotFoundException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Scanner;

public class ReadMQSC {
	public static void readMQSC() throws SQLException {
		String[][] queue_managers = InitializeQueueManagers.initializeQueueManagers();
		for(int i = 0; i < queue_managers.length; i++) {
			//File myObj = new File("C:\\Shared\\Career\\Software Engineering\\Projects\\mqed\\" + queue_managers[i][1] + ".mqsc");
			File myObj = new File("/home/pc985766/mqsc/" + queue_managers[i][1] + ".mqsc");
			System.out.println("Queue manager: " + queue_managers[i][1]);
			String new_objects_string = "";
			String[][] current_objects = selectSQL(queue_managers, i); // Get existing objects from db read
		    try (Scanner myReader = new Scanner(myObj)) {
		      while (myReader.hasNextLine()) {
		        String data = myReader.nextLine();
		        String parsed_line = parseMQSCLine(data);
		        if(!parsed_line.equals("")) {
		        	new_objects_string += parsed_line;
		        }
		      }
		    } catch (FileNotFoundException e) {
		      System.out.println("An error occurred.");
		      e.printStackTrace();
		    }
		    String[] unfiltered_new_objects = new_objects_string.split("\n"); // Get new objects from dmpcfg file read
		    String[] new_objects = UnfilteredObjectDuplicateRemoval.filterNewObjects(unfiltered_new_objects); // Ensure no duplicates
		    
		    compareNewCurrent(new_objects, current_objects, queue_managers, i);
		}
	}

	public static String parseMQSCLine(String line) {
		String [] splitted_lines = line.split("\n");
		for(int i = 0; i < splitted_lines.length; i++) {
			if(splitted_lines[i].contains("CHLTYPE(CLUSRCVR)")) {
				String[] splitted_line_2 = splitted_lines[i].split(" ");
				String[] splitted_line_3 = splitted_line_2[1].split("'");
				return "1," + splitted_line_3[1] + "\n";
			} else if(splitted_lines[i].contains("CHLTYPE(CLUSSDR)")) {
				String[] splitted_line_2 = splitted_lines[i].split(" ");
				String[] splitted_line_3 = splitted_line_2[1].split("'");
				return "2," + splitted_line_3[1] + "\n";
			}/* else if(splitted_lines[i].contains("LISTENER")) {
				String[] splitted_line_2 = splitted_lines[i].split("'");
				return "3," + splitted_line_2[1] + "\n";
			} else if(splitted_lines[i].contains("NAMELIST")) {
				String[] splitted_line_2 = splitted_lines[i].split("'");
				return "4," + splitted_line_2[1] + "\n";
			} */else if(splitted_lines[i].contains("QALIAS")) {
				String[] splitted_line_2 = splitted_lines[i].split("'");
				if(splitted_line_2.length > 3){
					return "5," + splitted_line_2[1] + " " + splitted_line_2[3] + "\n";
				} else {
					return "5," + splitted_line_2[1] + "\n";
				}
			} else if(splitted_lines[i].contains("QLOCAL")) {
				String[] splitted_line_2 = splitted_lines[i].split("'");
				if(splitted_line_2[2].contains("CLUSTER")) {
					return "6," + splitted_line_2[1] + " " + splitted_line_2[1].substring(0, 14) + "\n";
				}
				return "6," + splitted_line_2[1] + "\n";
			} else if(splitted_lines[i].contains("QREMOTE")) {
				String[] splitted_line_2 = splitted_lines[i].split("'");
				return "7," + splitted_line_2[1] + "\n";
			} else if(splitted_lines[i].contains("CHLTYPE(RCVR)")) {
				String[] splitted_line_2 = splitted_lines[i].split(" ");
				String[] splitted_line_3 = splitted_line_2[1].split("'");
				return "8," + splitted_line_3[1] + "\n";
			} else if(splitted_lines[i].contains("CHLTYPE(SDR)")) {
				String[] splitted_line_2 = splitted_lines[i].split(" ");
				String[] splitted_line_3 = splitted_line_2[1].split("'");
				return "9," + splitted_line_3[1] + "\n";
			} else if(splitted_lines[i].contains("CHLTYPE(SVR)")) {
				String[] splitted_line_2 = splitted_lines[i].split(" ");
				String[] splitted_line_3 = splitted_line_2[1].split("'");
				return "10," + splitted_line_3[1] + "\n";
			} else if(splitted_lines[i].contains("CHLTYPE(SVRCONN)")) {
				String[] splitted_line_2 = splitted_lines[i].split(" ");
				String[] splitted_line_3 = splitted_line_2[1].split("'");
				return "11," + splitted_line_3[1] + "\n";
			}
		}
		return "";
	}
	
	private static String[][] selectSQL(String[][] queue_managers, int queue_manager_index) throws SQLException {
		ArrayList<String> queries = new ArrayList<String>();
		queries.add("SELECT object_id FROM object_queue_manager WHERE queue_manager_id = (SELECT id FROM queue_manager WHERE name = '" + queue_managers[queue_manager_index][1] + "')");
		ArrayList<String> search_result = PostgresqlConnector.runSelectQueries(queries);
		String[][] current_objects = new String[0][0];
		if(search_result.size() > 0) {
			current_objects = new String[search_result.size()][2];
			for(int i = 0; i < search_result.size(); i++) {
				current_objects[i][0] = search_result.get(i);
			}
			
			queries.clear();
			for(int i = 0; i < current_objects.length; i++) {
				queries.add("SELECT name FROM object WHERE id = " + current_objects[i][0]);
			}
			search_result = PostgresqlConnector.runSelectQueries(queries);
			for(int i = 0; i < search_result.size(); i++) {
				current_objects[i][1] = search_result.get(i);
			}
		}
		
		return current_objects;
	}
	
	private static void compareNewCurrent(String[] new_objects, String[][] current_objects, String[][] queue_managers, int queue_manager_index) throws SQLException {
		ArrayList<String> queries = new ArrayList<String>();
		for(int i = 0; i < current_objects.length; i++) {
			boolean exists = false;
			for(int j = 0; j < new_objects.length; j++) {
				if(!new_objects[j].equals("")) {
					String[] new_objects_type = new_objects[j].split(",");
					if(current_objects[i][1].equals(new_objects_type[1])) {
						exists = true;
						break;
					}
				}
			}
			if(!exists) {
				queries.add("DELETE FROM object_queue_manager WHERE object_id = " + current_objects[i][0] + " AND queue_manager_id = " + queue_managers[queue_manager_index][0]);
			}
		}
		
		PostgresqlConnector.runQueries(queries);
		
		int object_id = 1;
		queries.clear();
		queries.add("SELECT id FROM object ORDER BY id DESC LIMIT 1");
		ArrayList<String> search_result = PostgresqlConnector.runSelectQueries(queries);
		if(search_result.size() == 1) {
			object_id = Integer.parseInt(search_result.get(0));
			object_id++;
		} // Get the new object id in sequence
		
		queries.clear();
		ArrayList<String> new_objects_of_queue_manager = new ArrayList<String>();
		for(int i = 0; i < new_objects.length; i++) {
			boolean exists = false;
			for(int j = 0; j < current_objects.length; j++) {
				if(!new_objects[i].equals("")) {
					String[] new_objects_type = new_objects[i].split(",");
					if(new_objects_type[1].equals(current_objects[j][1])) {
						exists = true;
						break;
					}
				}
			}
			if(!exists) {
				if(!new_objects[i].equals("")) {
					new_objects_of_queue_manager.add(new_objects[i]);
					String[] new_objects_type = new_objects[i].split(",");
					//System.out.println("New object of queue manager: " + new_objects_type[1]);
					queries.add("SELECT name FROM object WHERE name = '" + new_objects_type[1] + "'");
				}
			}
		}
		
		search_result = PostgresqlConnector.runSelectQueries(queries);
		queries.clear();
		for(int i = 0; i < new_objects_of_queue_manager.size(); i++) {
			boolean exists = false;
			for(int j = 0; j < search_result.size(); j++) {
				String[] new_objects_of_queue_manager_type = new_objects_of_queue_manager.get(i).split(",");
				if(new_objects_of_queue_manager_type[1].equals(search_result.get(j))) {
					exists = true;
					break;
				}
			}
			String[] new_objects_of_queue_manager_type = new_objects_of_queue_manager.get(i).split(",");
			if(!exists) {
				//System.out.println("Does not exist in DB: " + new_objects_of_queue_manager_type[1]);
				queries.add("INSERT INTO \"object\" VALUES (" + object_id + ", '" + new_objects_of_queue_manager_type[1] + "')");
				queries.add("INSERT INTO \"object_queue_manager\" VALUES (" + object_id + ", " + queue_managers[queue_manager_index][0] + ")");
				
				String component_name = "";
				String[] splitted_object_name = new_objects_of_queue_manager_type[1].split("\\.");
				if(splitted_object_name.length > 2) {
					if(splitted_object_name[1].equals("AL") || splitted_object_name[1].equals("QL")) {
						component_name = splitted_object_name[2];
					}
					if(splitted_object_name[1].equals("SVRCONN")) {
						component_name = splitted_object_name[0];
					}
				}
				if(splitted_object_name.length > 4) {
					if(splitted_object_name[1].equals("CL")) {
						component_name = splitted_object_name[3];
					}
				}
				ArrayList<String> query = new ArrayList<String>();
				query.add("SELECT id FROM application WHERE component_name = '" + component_name + "'");
				ArrayList<String> query_result = PostgresqlConnector.runSelectQueries(query);
				String component_id;
				if(query_result.size() == 1) {
					component_id = query_result.get(0);
				} else {
					component_id = "128";
				}
				queries.add("INSERT INTO \"object_application\" VALUES (" + object_id + ", " + component_id + ")");
				
				queries.add("INSERT INTO \"object_object_type\" VALUES (" + object_id + ", " + new_objects_of_queue_manager_type[0] + ")");
				object_id++;
			} else {
				//System.out.println("Exists in DB: " + new_objects_of_queue_manager_type[1]);
				int existing_object_id = 0;
				ArrayList<String> id_query = new ArrayList<String>();
				id_query.add("SELECT id FROM object WHERE name = '" + new_objects_of_queue_manager_type[1] + "'");
				ArrayList<String> id_query_result = PostgresqlConnector.runSelectQueries(id_query);
				existing_object_id = Integer.parseInt(id_query_result.get(0));
				//System.out.println("Existing object ID: " + existing_object_id);
				queries.add("INSERT INTO \"object_queue_manager\" VALUES (" + existing_object_id + ", " + queue_managers[queue_manager_index][0] + ")");
			}
		}
		PostgresqlConnector.runQueries(queries); // Added new queues to DB
	}
}