package Apple;

import java.util.*;

public class HighestRatedFoodPerCuisineUnderRatingChanges {

	public static void main(String[] args) {

	}

	/* Source: https://prachub.com/coding-questions/highest-rated-food-per-cuisine-under-rating-updates-with-a-lexicographic-tie-break
	 * variation of LC-2353
	 * 
	 * 
	 * */
	
	static class Food {
        String name;
        String cuisine;
        int rating;

        Food(String name, String cuisine, int rating) {
            this.name = name;
            this.cuisine = cuisine;
            this.rating = rating;
        }
    }
	
//	public List<String> run_rating_tracker(String[] foods, String[] cuisines, int[] ratings, List<List<String>> operations) {
//        return null;
//    }
	
	public List<String> runRatingTracker(
            String[] foods,
            String[] cuisines,
            int[] ratings,
            String[][] operations) {
		
		Map<String, Food> foodMap = new HashMap<>(); // {food-name, Food}
        Map<String, TreeSet<Food>> cuisineMap = new HashMap<>(); // {Cuisine, Set<Food>}
        
        Comparator<Food> comparator = (a,b) -> {
        	if(a.rating != b.rating) { 
        		return Integer.compare(a.rating, b.rating);
        	}
        	return a.name.compareTo(b.name);
        };
        
        // Initialize the tracker
        for(int i=0; i<foods.length; i++) {
        	Food food = new Food(foods[i], cuisines[i], ratings[i]);
        	
        	foodMap.put(food.name, food);
        	
        	if(!cuisineMap.containsKey(food.cuisine)) {
        		cuisineMap.put(food.cuisine, new TreeSet<>(comparator));
        		
        	}
        	cuisineMap.get(food.cuisine).add(food);
        }
        
        List<String> result = new ArrayList<>();

        // Process operations in order
        for (String[] op : operations) {

            if (op[0].equals("change")) {

                Food food = foodMap.get(op[1]);
                int newRating = Integer.parseInt(op[2]);

                if (food.rating == newRating) {
                    continue;
                }

                TreeSet<Food> set =
                        cuisineMap.get(food.cuisine);

                // Remove using the old rating
                set.remove(food);

                // Update and reinsert
                food.rating = newRating;
                set.add(food);

            } else if (op[0].equals("highest")) {

                TreeSet<Food> set = cuisineMap.get(op[1]);

                result.add(set.first().name);
            }
        }

        return result;
        
		
	}
	
	
}
