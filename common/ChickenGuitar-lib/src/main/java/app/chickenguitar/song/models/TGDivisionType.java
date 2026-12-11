/*
 * Created on 05-dic-2005
 *
 * TODO To change the template for this generated file go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
package app.chickenguitar.song.models;

import app.chickenguitar.song.factory.TGFactory;

/**
 * @author julian
 *
 * TODO To change the template for this generated type comment go to
 * Window - Preferences - Java - Code Style - Code Templates
 */
public abstract class TGDivisionType {

	public static final TGDivisionType[] DIVISION_TYPES = new TGDivisionType[]{
		newDivisionType(1,1),	// normal
		newDivisionType(2,3),	// Lien hai (duplet) - QD4
		newDivisionType(3,2),	// Triplet
		newDivisionType(4,3),	//Liên 4
		newDivisionType(5,4),
		newDivisionType(6,4),
		newDivisionType(7,4),
		newDivisionType(9,8),
		newDivisionType(10,8),
		newDivisionType(11,8),
		newDivisionType(12,8),
		newDivisionType(13,8),
	};

	// Alias for better code readability
	public static final TGDivisionType NORMAL = DIVISION_TYPES[0];

	/**
	 * Lien ba (3:2).
	 *
	 * <p>CO TEN rieng chu khong de ai danh chi so cung vao {@link #DIVISION_TYPES}:
	 * QD4 chen 2:3 vao giua, va moi cho dung {@code DIVISION_TYPES[1]} de chi lien
	 * ba da thanh sai mot o. Them mot ti le nua thi lai lech lan nua - nen tra cuu
	 * bang {@link #getDivisionType(int)} hoac dung hang so nay.
	 */
	public static final TGDivisionType TRIPLET = getDivisionType(3);

	/**
	 * Lay ti le theo so not "vao" (enters). Tra ve {@link #NORMAL} neu khong co.
	 *
	 * <p>Moi gia tri enters trong {@link #DIVISION_TYPES} la duy nhat, nen mot con
	 * so la du de chi dung mot ti le, va khong phu thuoc thu tu trong mang.
	 */
	public static TGDivisionType getDivisionType(int enters) {
		for(int i = 0; i < DIVISION_TYPES.length; i ++) {
			if( DIVISION_TYPES[i].getEnters() == enters ) {
				return DIVISION_TYPES[i];
			}
		}
		return NORMAL;
	}

	/**
	 * Cantidad de Duraciones que entran en los tiempos
	 */
	private int enters;
	/**
	 * Tiempos
	 */
	private int times;

	public TGDivisionType(){
		this.enters = 1;
		this.times = 1;
	}

	public int getEnters() {
		return this.enters;
	}

	public void setEnters(int enters) {
		this.enters = enters;
	}

	public int getTimes() {
		return this.times;
	}

	public void setTimes(int times) {
		this.times = times;
	}

	public long convertTime(long time){
		return time * this.times / this.enters;
	}

	public boolean isEqual(TGDivisionType divisionType){
		return (divisionType.getEnters() == getEnters() && divisionType.getTimes() == getTimes());
	}

	public TGDivisionType clone(TGFactory factory){
		TGDivisionType tgDivisionType = factory.newDivisionType();
		tgDivisionType.copyFrom(this);
		return tgDivisionType;
	}

	public void copyFrom(TGDivisionType divisionType){
		this.setEnters(divisionType.getEnters());
		this.setTimes(divisionType.getTimes());
	}

	private static TGDivisionType newDivisionType(int enters,int times){
		TGDivisionType divisionType = new TGFactory().newDivisionType();
		divisionType.setEnters(enters);
		divisionType.setTimes(times);
		return divisionType;
	}

}
