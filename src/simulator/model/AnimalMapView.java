package simulator.model;

import java.util.function.Predicate;
import java.util.List;

public interface AnimalMapView extends MapInfo, FoodSupplier {  
	public List<Animal> getAnimalsInRange(Animal e, Predicate<Animal> filter);  
}