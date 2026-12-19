package base;

public class UnfilteredObjectDuplicateRemoval { 
	public static String[] filterNewObjects(String[] new_objects) {
		for(int i = 0; i < new_objects.length; i++) {
			for(int j = i+1; j < new_objects.length; j++) {
				if(i == j) {
					continue;
				}
				if(new_objects[i].equals("") || new_objects[j].equals("")) {
					continue;
				}
				if(new_objects[i].substring(2).equals(new_objects[j].substring(2))) {
					new_objects[j] = "";
				}
			}
		}
		return new_objects;
	}
}
