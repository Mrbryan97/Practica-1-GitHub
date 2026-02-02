package simulator.model;

import java.util.List;
import simulator.misc.Vector2D;

public class SelectClosest implements SelectionStrategy{

	@Override
	public Animal select(Animal a, List<Animal> as) {
		Vector2D originPos = a.getPosition();
		Animal dest = null;
		double distance = Double.MAX_VALUE;
		
		for(Animal aux : as) {
			// Busca al animal mas cercano al que busca destino
			if(a != aux && originPos.distanceTo(aux.getPosition()) < distance) {
				distance = originPos.distanceTo(aux.getPosition());
				dest = aux;
			}
		}
		
		return dest;
	}
	
	@Override 
	public SelectionStrategy copyStrategy() {
		return new SelectClosest();
	}
}
