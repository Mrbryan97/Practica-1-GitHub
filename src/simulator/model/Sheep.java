package simulator.model;

import simulator.misc.Utils;
import simulator.misc.Vector2D;

public class Sheep extends Animal {
	
	final static String SHEEP_GENETIC_CODE = "Sheep";
	final static double INIT_SIGHT_SHEEP = 40;
	final static double INIT_SPEED_SHEEP = 35;
	final static double NO_BOOST_FACTOR_SHEEP = 1.0;
	final static double BOOST_FACTOR_SHEEP = 2.0;
	final static double MAX_AGE_SHEEP = 8;
	final static double FOOD_DROP_BOOST_FACTOR_SHEEP = 1.2;
	final static double FOOD_DROP_RATE_SHEEP = 20.0;
	final static double DESIRE_THRESHOLD_SHEEP = 65.0;
	final static double DESIRE_INCREASE_RATE_SHEEP = 40.0;
	final static double PREGNANT_PROBABILITY_SHEEP = 0.9;
	final static Diet SHEEP_DIET = Diet.HERBIVORE;

	
	private Animal dangerSource;
	private SelectionStrategy dangerStrategy;
	
	public Sheep(SelectionStrategy mateStrategy, SelectionStrategy dangerStrategy,  Vector2D pos) {
		super(SHEEP_GENETIC_CODE, SHEEP_DIET, INIT_SIGHT_SHEEP, INIT_SPEED_SHEEP, mateStrategy, pos);
		this.dangerStrategy = dangerStrategy;
		this.dangerSource = null;
	}
	
	public Sheep(Sheep p1, Animal p2) {
		super(p1, p2);
		this.dangerStrategy = p1.dangerStrategy;
		this.dangerSource = null;
	}
	
	/*
	 * Mueve hacia el objetivo. BonusSPD se multiplica al factor de movimiento para poder "correr"
	 */
	
	

	
	private void searchDanger() {
		// TODO: Implementar searchDanger()
		//dangerSource = dangerStrategy.select(this, getAnimalsInRange());
	}
	
	private void normalMovement(double dt) {
		move(NO_BOOST_FACTOR_SHEEP, dt);
		setAge(getAge() + dt);
		setEnergy(clamp(getEnergy() - dt * FOOD_DROP_RATE_SHEEP, 0.0, MAX_ENERGY));
		setDesire(clamp(getDesire() + dt * DESIRE_INCREASE_RATE_SHEEP, 0.0, MAX_DESIRE));
	}
	
	private void boostMovement(double dt) {
		move(BOOST_FACTOR_SHEEP, dt);
		setAge(getAge() + dt);
		setEnergy(clamp(getEnergy() - dt * FOOD_DROP_RATE_SHEEP * FOOD_DROP_BOOST_FACTOR_SHEEP,
				0.0, MAX_ENERGY));
		setDesire(clamp(getDesire() + dt * DESIRE_INCREASE_RATE_SHEEP, 0.0, MAX_DESIRE));
	}
	
	@Override
	protected void doNormal(double dt) {
		// Si ha llegado a su objetivo cambia de objetivo
		if(collidingWithTarget()) {
			NewTarget();
		}
		
		// Se mueve y ajusta los parametros de edad, energia y deseo
		normalMovement(dt);
		
		// Se cambia, si se cumplen las condiciones, el estado
		if(dangerSource == null) 
			searchDanger();
		if(dangerSource != null)
			setState(State.DANGER);
		if(getDesire() > DESIRE_THRESHOLD_SHEEP)
			setState(State.MATE);
	}
	
	@Override
	protected void doMate(double dt) {
		// Comprobar que el mateTarget sigue siendo valido
		if(getMateTarget() != null && (getMateTarget().isDead() || getMateTarget().outOfSight(this)))
			setMateTarget(null);
		if(getMateTarget() == null)
			searchMate();
		
		// Logica de movimiento y del baby
		if(getMateTarget() == null) 
			normalMovement(dt);
		else {
			boostMovement(dt);
			if(collidingWithTarget()) {
				setDesire(0);
				getMateTarget().setDesire(0);
				
				// Se genera un numero entre 0 y 1 y si esta por encima de la probabilidad de generar
				// un bebe se asigna el bebe a este animal
				double baby_chance = Utils.randomDouble(0,  1);
				if(baby_chance > 1 - PREGNANT_PROBABILITY_SHEEP)
					setBaby(new Sheep(this, getMateTarget()));
			}
		}
		
		// Logica de cambio de estados
		if(dangerSource == null)
			searchDanger();
		if(dangerSource != null)
			setState(State.DANGER);
		else if(getDesire() < DESIRE_THRESHOLD_SHEEP)
			setState(State.NORMAL);
		
	}
	
	@Override
	protected void doDanger(double dt) {
		// Si el riesgo esta muerto ponerlo null
		if(dangerSource != null && dangerSource.getState() == State.DEAD)
			dangerSource = null;
		
		// Si existe riesgo correr, sino caminar
		if(dangerSource == null) {
			normalMovement(dt);
		}
		else {
			// Esto hace pos.plus(pos.minus(dangerSource.pos).direction) para ir en contra del peligro
			setDestination(getPosition().plus(getPosition().minus(dangerSource.getPosition()).direction()));
			boostMovement(dt);
		}
		
		// Cambia, si se cumplen las condiciones, de estado
		if(dangerSource == null || 
				getPosition().distanceTo(dangerSource.getPosition()) > getSightRange())
			searchDanger();
		if(dangerSource == null)
			if(getDesire() > DESIRE_THRESHOLD_SHEEP)
				setState(State.MATE);
			else 
				setState(State.NORMAL);
	
	}
		
	
	@Override
	public void update(double dt) {
		if(getState() == State.DEAD) 
			return;
		stateAction(dt);
		adjustPos();
		isItDead(MAX_AGE_SHEEP);
		askForFood();		
	}

	@Override
	protected void setNormalStateAction() {
		dangerSource = null;
		setMateTarget(null);
	}

	@Override
	protected void setHungerStateAction() {
		// Nunca esta en HUNGER la SHEEP
	}

	@Override
	protected void setDangerStateAction() {
		setMateTarget(null);		
	}

	@Override
	protected void setMateStateAction() {
		dangerSource = null;		
	}

	@Override
	protected void setDeadStateAction() {
		// TODO setDeadStateAction
		
	}

	protected SelectionStrategy copyStrategy() {
		return getMateStrategy().copyStrategy();
	}

}
