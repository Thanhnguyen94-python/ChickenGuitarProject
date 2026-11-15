package app.chickenguitar.graphics.control;

/**
 * Ket qua do mot diem (x,y) tren man hinh ra vi tri trong ban nhac.
 *
 * <p>Vat chua du lieu thuan, khong co logic. Do {@link TGHitTester} tao ra.
 */
public class TGHitPoint {

	/** Khong cham vao khuong nhac nao. */
	public static final int REGION_NONE = 0;
	/** Cham vao vung tablature (6 dong day dan). */
	public static final int REGION_TABLATURE = 1;
	/** Cham vao vung khuong nhac 5 dong. */
	public static final int REGION_SCORE = 2;

	private TGTrackImpl track;
	private TGMeasureImpl measure;
	private TGBeatImpl beat;
	private long start;
	private int region;
	private int stringNumber;
	private int scorePosition;
	private int midiValue;
	private float snapX;
	private float snapY;

	public TGTrackImpl getTrack() {
		return this.track;
	}

	public void setTrack(TGTrackImpl track) {
		this.track = track;
	}

	public TGMeasureImpl getMeasure() {
		return this.measure;
	}

	public void setMeasure(TGMeasureImpl measure) {
		this.measure = measure;
	}

	/** Not (phach) duoc chon lam moc khop. Co the null khi o nhip rong. */
	public TGBeatImpl getBeat() {
		return this.beat;
	}

	public void setBeat(TGBeatImpl beat) {
		this.beat = beat;
	}

	/** Thoi diem (tick) da khop vao phach gan nhat. */
	public long getStart() {
		return this.start;
	}

	public void setStart(long start) {
		this.start = start;
	}

	public int getRegion() {
		return this.region;
	}

	public void setRegion(int region) {
		this.region = region;
	}

	/**
	 * So hieu day theo MO HINH (1 = day cao nhat). Chi co nghia khi
	 * {@link #getRegion()} la {@link #REGION_TABLATURE}.
	 */
	public int getStringNumber() {
		return this.stringNumber;
	}

	public void setStringNumber(int stringNumber) {
		this.stringNumber = stringNumber;
	}

	/**
	 * Bac tren khuong nhac, cung quy uoc voi {@link TGNotation#computePosition}:
	 * 0 = dong tren cung, so cang lon cang xuong thap. Chi co nghia khi
	 * {@link #getRegion()} la {@link #REGION_SCORE}.
	 */
	public int getScorePosition() {
		return this.scorePosition;
	}

	public void setScorePosition(int scorePosition) {
		this.scorePosition = scorePosition;
	}

	/** Cao do MIDI suy ra tu bac tren khuong nhac, hoac -1 neu chua biet. */
	public int getMidiValue() {
		return this.midiValue;
	}

	public void setMidiValue(int midiValue) {
		this.midiValue = midiValue;
	}

	/** Toa do man hinh cua o se roi vao - dung de ve not mo. */
	public float getSnapX() {
		return this.snapX;
	}

	public void setSnapX(float snapX) {
		this.snapX = snapX;
	}

	public float getSnapY() {
		return this.snapY;
	}

	public void setSnapY(float snapY) {
		this.snapY = snapY;
	}

	public boolean isValid() {
		return (this.region != REGION_NONE && this.measure != null && this.track != null);
	}
}
