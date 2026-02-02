package simulator.model;

import java.util.List;

public class SelectYoungest implements SelectionStrategy {

	@Override
	public Animal select(Animal a, List<Animal> as) {
		Animal dest = null;
		double destAge = Double.MAX_VALUE;
		
		for(Animal aux : as) {
			// Busca al animal mas cercano al que busca destino
			if(a != aux && aux.getAge() < destAge) {
				destAge = aux.getAge();
				dest = aux;
			}
		}
		
		return dest;
	}

	@Override 
	public SelectionStrategy copyStrategy() {
		return new SelectYoungest();
	}
}
