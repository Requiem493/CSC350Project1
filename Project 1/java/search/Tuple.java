package search;

public class Tuple{
	private final Action action;
	private final State state;
	
	public Tuple(Action act, State st){
		this.action = act;
		this.state = st;
	}
	
	public Action getAction(){
		return this.action;
	}
	
	public State getState(){
		return this.state;
	}
	
	@Override
	public final String toString(){
		return "("+this.action+", "+this.state+")";
	}
}