package base;

public class ObjectParser { 
	public static String[] filterNewObjects(String[] new_objects) {
		for(int i = 0; i < new_objects.length; i++) {
			System.out.println(new_objects[i]);
			for(int j = i+1; j < new_objects.length; j++) {
				System.out.println(new_objects[j]);
				if(i == j) {
					System.out.println("continue");
					continue;
				}
				if(new_objects[i].equals("") || new_objects[j].equals("")) {
					continue;
				}
				if(new_objects[i].substring(2).equals(new_objects[j].substring(2))) {
					System.out.println("duplicate");
					new_objects[j] = "";
				}
			}
		}
		return new_objects;
	}
}
