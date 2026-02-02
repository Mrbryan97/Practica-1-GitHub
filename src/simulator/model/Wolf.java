package simulator.model;

import simulator.misc.*;

public class Wolf extends Animal {
	
	final static String WOLF_GENETIC_CODE = "Wolf";
	final static double INIT_SIGHT_WOLF = 50;
	final static double INIT_SPEED_WOLF = 60;
	final static double BOOST_FACTOR_WOLF = 3.0;
	final static double MAX_AGE_WOLF = 14.0;
	final static double FOOD_THRSHOLD_WOLF = 50.0;
	final static double FOOD_DROP_BOOST_FACTOR_WOLF = 1.2;
	final static double FOOD_DROP_RATE_WOLF = 18.0;
	final static double FOOD_DROP_DESIRE_WOLF = 10.0;
	final static double FOOD_EAT_VALUE_WOLF = 50.0;
	final static double DESIRE_THRESHOLD_WOLF = 65.0;
	final static double DESIRE_INCREASE_RATE_WOLF = 30.0;
	final static double PREGNANT_PROBABILITY_WOLF = 0.75;
	final static Diet WOLF_DIET = Diet.CARNIVORE;
	
	Animal huntTarget;
	SelectionStrategy huntingStrategy;

	public Wolf(SelectionStrategy mateStrategy, SelectionStrategy huntingStrategy,  Vector2D pos) {
		super(WOLF_GENETIC_CODE, WOLF_DIET, INIT_SIGHT_WOLF, INIT_SPEED_WOLF, mateStrategy, pos);
		this.huntingStrategy = huntingStrategy;
		this.huntTarget = null;
	}
	
	public Wolf(Wolf p1, Animal p2) {
		super(p1, p2);
		this.huntingStrategy = p1.copyStrategy();
		this.huntTarget = null;
	}
	
	@Override
	public void update(double dt) {
		if(getState() == State.DEAD) 
			return;
		stateAction(dt);
		adjustPos();
		isItDead(MAX_AGE_WOLF);
		askForFood();		
	}

	@Override
	protected void setNormalStateAction() {
		this.huntTarget = null;
		setMateTarget(null);
	}

	@Override
	protected void setHungerStateAction() {
		setMateTarget(null);
	}

	@Override
	protected void setDangerStateAction() {
		// Un WOLF nunca esta en danger
	}

	@Override
	protected void setMateStateAction() {
		this.huntTarget = null;
	}

	@Override
	protected void setDeadStateAction() {
		// TODO Auto-generated method stub					
	}

	protected SelectionStrategy copyStrategy() {
		return this.huntingStrategy.copyStrategy();
	}
}
