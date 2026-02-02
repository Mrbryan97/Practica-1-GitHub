package simulator.model;

import simulator.misc.Vector2D;

import java.util.List;

import org.json.*;
import simulator.misc.Messages;
import simulator.misc.Utils;

public abstract class Animal implements AnimalInfo, Entity{
	
	final static double INIT_ENERGY = 100.0;
	final static double INIT_DESIRE = 0.0;
	final static double MUTATION_TOLERANCE = 0.2;
	final static double NEARBY_FACTOR = 60.0;
	final static double COLLISION_RANGE = 8;
	final static double HUNGER_DECAY_EXP_FACTOR = 0.007;
	final static double MAX_ENERGY = 100.0;
	final static double MAX_DESIRE = 100.0;
	
	
	private String geneticCode;
	private Diet diet;
	private State state;
	private Vector2D pos;
	private Vector2D dest;
	private double energy;
	private double speed;
	private double age;
	private double desire;
	private double sightRange;
	private Animal mateTarget;
	private Animal baby;
	private AnimalMapView regionMngr; 
	private SelectionStrategy mateStrategy;
	
	/* 
	Constructores 
	*/
	protected Animal(String geneticCode, Diet diet, double sightRange,
			double initSpeed, SelectionStrategy mateStrategy, Vector2D pos) throws IllegalArgumentException {
		
		// Validacion de parametros 
		
		if(geneticCode.isEmpty() || geneticCode.isBlank())
			throw new IllegalArgumentException(Messages.EmptyString);
		if(sightRange < 0)
			throw new IllegalArgumentException(Messages.NegativeSightRange);
		if(initSpeed < 0) 
			throw new IllegalArgumentException(Messages.NegativeSpeed);
		if(mateStrategy == null)
			throw new IllegalArgumentException(Messages.NullMateStrategy);
		
		// Asignacion de valores 
		
		this.geneticCode = geneticCode;
		this.diet = diet;
		this.sightRange = sightRange;
		this.speed = Utils.getRandomizedParameter(initSpeed, 0.1);
		this.mateStrategy = mateStrategy;
		this.state = State.NORMAL;
		this.energy = INIT_ENERGY;
		this.desire = INIT_DESIRE;
		this.dest = null;
		this.baby = null;
		this.mateTarget = null;
		this.regionMngr = null; 
		
	}
	
	protected Animal(Animal p1, Animal p2) {
		
		this.dest = null;
		this.baby = null;
		this.mateTarget = null;
//		this.regionMngr = null; TODO: Constructor de animal, regionMngr
		this.state = State.NORMAL;
		this.desire = INIT_DESIRE;		
		this.geneticCode = p1.getGeneticCode();
		this.diet = p1.getDiet();
//		this.mateStrategy = p2.getMateStrategy(); TODO: getMateStrategy()
		this.energy = (p1.getEnergy() + p2.getEnergy()) / 2;
		this.pos = p1.getPosition().plus(Vector2D.getRandomVector(-1,1).scale(60.0*(Utils.RAND.nextGaussian()+1)));
		this.sightRange = Utils.getRandomizedParameter((p1.getSightRange()+p2.getSightRange())/2, 0.2);
		this.speed = Utils.getRandomizedParameter((p1.getSpeed()+p2.getSpeed())/2, 0.2);
	}
	
	/*
	 * Getters
	 */
	
	// De la interfaz animalInfo
	@Override 
	public State getState() { return state; }
	@Override 
	public Vector2D getPosition() { return pos; }
	@Override
	public String getGeneticCode() { return geneticCode; }
	@Override
	public Diet getDiet() { return diet; }
	@Override
	public double getSpeed() { return speed; }
	@Override
	public double getSightRange() { return sightRange; }
	@Override 
	public double getEnergy() { return energy; }
	@Override 
	public double getAge() { return age; }
	@Override
	public Vector2D getDestination() { return dest; }
	@Override 
	public boolean isPregnant() { return baby != null; }
		
	// Propios (Tener en cuenta que estos pasan referencia, no modificar lo que se devuelve)
	protected double getDesire() { return desire; }
	protected SelectionStrategy getMateStrategy() { return mateStrategy; }
	protected Animal getMateTarget() { return mateTarget; }
	/*
	 * Setters
	 */
	abstract protected void setNormalStateAction();
	abstract protected void setHungerStateAction();
	abstract protected void setDangerStateAction();
	abstract protected void setMateStateAction();
	abstract protected void setDeadStateAction();
	protected void setState(State state) {
	  	this.state = state;
	  	switch (state) {
	  	case NORMAL:
	  		setNormalStateAction();
	  		break;
	  	case HUNGER:
	  		setHungerStateAction();
	  		break;
	  	case DANGER:
	  		setDangerStateAction();
	  		break;
	  	case MATE:
	  		setMateStateAction();
	  		break;
	  	case DEAD:
	  		setDeadStateAction();
	  		break;
	  	}
	}
	protected void setMateTarget(Animal target) { this.mateTarget = target;	}
	protected void setAge(double age) {	this.age = age; }
	protected void setEnergy(double energy) { this.energy = energy; }
	protected void setDesire(double desire) { this.desire = desire; }
	protected void setMateStrategy(SelectionStrategy strat) { this.mateStrategy = strat; }
	protected void setDestination(Vector2D dest) { this.dest = dest; }
	protected void setBaby(Animal baby) { this.baby = baby; }
	/*
	 * Metodos
	 */
	
	protected Vector2D randomDestination() {
		double x = Utils.randomDouble(0,  regionMngr.getWidth());
		double y = Utils.randomDouble(0,  regionMngr.getHeight());
		return new Vector2D(x, y);
	}
	void init(AnimalMapView regMngr) {
		this.regionMngr = regMngr;
		
		if(pos == null) {
			pos = randomDestination();
		}
		else {
			double x = pos.getX(), y = pos.getY();
			int width = regionMngr.getWidth(), height = regionMngr.getHeight();
			while (x >= width) x = (x - width);  
			while (x < 0) x = (x + width);  
			while (y >= height) y = (y - height);  
			while (y < 0) y = (y + height);
			pos = new Vector2D(x, y);
		}
	}
	
	Animal devolverBaby() {
		Animal retBaby = this.baby;
		this.baby = null;
		return retBaby;
	}
	
	protected void move(double speed) {
		pos = pos.plus(dest.minus(pos).direction().scale(speed));
	}
	
	public JSONObject asJSON() {
		// TODO: Mirar como devolver la estructura del enunciado
		JSONObject jo = new JSONObject();
		JSONArray ja = new JSONArray();
		ja.put(pos.getX());
		ja.put(pos.getY());
		jo.put("pos", ja);
		jo.put("gcode", this.geneticCode);
		jo.put("diet", this.diet.name());
		jo.put("state", this.state.name());
		return jo;
	}
	
	protected boolean collidingWithTarget() {
		return getDestination().distanceTo(getPosition()) < COLLISION_RANGE;
	}
	
	/*
	 * Asegura que el valor recibido este entre los dos dados
	 */
	protected double clamp(double value, double min, double max) {
		if(value < min)
			return min;
		if(value > max)
			return max;
		return value;
	}
	
	protected void move(double bonusSPD, double dt) {
		move(bonusSPD * getSpeed() * dt * Math.exp((getEnergy()-100.0)*0.007));
	}
	protected void NewTarget() {
		setDestination(randomDestination());
	}
	abstract protected SelectionStrategy copyStrategy();
	
	// Los metodos que tienen que sobrescribir las subclases para la logica de estado
	protected void doNormal(double dt) {}
	protected void doMate(double dt) {}
	protected void doDanger(double dt) {}
	protected void doHunger(double dt) {}
	
	protected void stateAction(double dt) {
		switch(getState()) {
		case State.NORMAL:
			doNormal(dt);
			break;
		case State.MATE:
			doMate(dt);
			break;
		case State.DANGER:
			doDanger(dt);
			break;
		case State.HUNGER:
			doHunger(dt);
			break;
		default:
			break;
		}
		
	}
	
	// Este sirve para ver si esta muerto
	protected boolean isDead() {
		return getState() == State.DEAD;
	}
	// Este sirve para ver si deberia morir
	protected void isItDead(double age_limit) {
		if(getEnergy() == 0.0 || getAge() > age_limit) {
			setState(State.DEAD);
		}
	}
	
	// Recibe el otro animal y determina si el otro animal puede ver a este animal
	protected boolean outOfSight(Animal other) {
		return other.getPosition().distanceTo(getPosition()) < other.getSightRange();
	}
	protected void adjustPos() {
		// TODO: implementar el ajuste de posicion
	}
	
	protected void askForFood() {
		// TODO: implementar askForFood
	}
	
	protected void searchMate() {
		// TODO: Implementar la seleccion de una nueva pareja
	}
//  TODO: implementar getAnimalsInRange en Animal	
//	protected List<Animal> getAnimalsInRange(Strategy){
//		return regionMngr.getAnimalsInRange(mateTarget, null)
//	}
}
