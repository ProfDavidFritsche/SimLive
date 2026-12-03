package simlive.model;

import java.util.Arrays;

import simlive.SimLive;

public class TimeTable implements DeepEqualsInterface {

	private double[] time;
	private double[] factor;
	public enum Type {TABLE, SINE_FUNCTION}
	private Type type;
	private double omega;
	private double phaseShift;
	private double start;
	private double end;
	
	public TimeTable(double[] time, double[] factor) {
		this.time = time;
		this.factor = factor;
		type = Type.TABLE;
		omega = 0;
		phaseShift = 0;
		start = 0;
		end = SimLive.model.getTotalDuration();
	}
	
	public TimeTable() {
		time = new double[2];
		factor = new double[2];
		time[1] = SimLive.model.getTotalDuration();
		factor[1] = 1.0;
		type = Type.TABLE;
		omega = 0;
		phaseShift = 0;
		start = 0;
		end = SimLive.model.getTotalDuration();
	}

	public TimeTable clone() {
		TimeTable timeTable = new TimeTable();
		timeTable.time = Arrays.copyOf(this.time, this.time.length);
		timeTable.factor = Arrays.copyOf(this.factor, this.factor.length);
		timeTable.type = this.type;
		timeTable.omega = this.omega;
		timeTable.phaseShift = this.phaseShift;
		timeTable.start = this.start;
		timeTable.end = this.end;
		return timeTable;
	}
	
	public Result deepEquals(Object obj, Result result) {
		TimeTable timeTable = (TimeTable) obj;
		if (!Arrays.equals(this.time, timeTable.time)) return Result.RECALC;
		if (!Arrays.equals(this.factor, timeTable.factor)) return Result.RECALC;
		if (this.type != timeTable.type) return Result.RECALC;
		if (this.omega != timeTable.omega) return Result.RECALC;
		if (this.phaseShift != timeTable.phaseShift) return Result.RECALC;
		if (this.start != timeTable.start) return Result.RECALC;
		if (this.end != timeTable.end) return Result.RECALC;
		return result;
	}
	
	public Type getType() {
		return type;
	}

	public void setType(Type type) {
		this.type = type;
	}

	public double getOmega() {
		return omega;
	}

	public void setOmega(double omega) {
		this.omega = omega;
	}

	public double getPhaseShift() {
		return phaseShift;
	}

	public void setPhaseShift(double phaseShift) {
		this.phaseShift = phaseShift;
	}

	public double getStart() {
		return start;
	}

	public void setStart(double start) {
		this.start = start;
	}

	public double getEnd() {
		return end;
	}

	public void setEnd(double end) {
		this.end = end;
	}

	public int getNumberOfRows() {
		return time.length;
	}
	
	public double getTime(int i) {
		return time[i];
	}
	
	public double getFactor(int i) {
		return factor[i];
	}
	
	public void setTime(double time, int i) {
		this.time[i] = time;
	}
	
	public void setFactor(double factor, int i) {
		this.factor[i] = factor;
	}
	
	public void setNumberOfRows(int nr) {
		time = Arrays.copyOf(time, nr);
		factor = Arrays.copyOf(factor, nr);
	}
	
	public boolean isFactorDefinedAtTime(double t) {
		switch (type) {
			case TABLE:
				return (t >= time[0] && t <= time[time.length-1]) || t < 0.0;
			case SINE_FUNCTION:
				return (t >= start && t <= end) || t < 0.0;
			default:
				return false;
		}
	}
	
	public double getFactorAtTime(double t) {
		if (t < 0.0) return 1.0;
		switch (type) {
			case TABLE:
				if (getNumberOfRows() == 1) {
					if (time[0] == t) {
						return factor[0];
					}
				}
				for (int i = 1; i < time.length; i++) {
					if (time[i] > t || i == time.length-1) {
						return factor[i-1]+(factor[i]-factor[i-1])/(time[i]-time[i-1])*(t-time[i-1]);
					}
				}
				return 0.0;
			case SINE_FUNCTION:
				return Math.sin(omega*t+phaseShift);
			default:
				return 0;
		}
	}

}
