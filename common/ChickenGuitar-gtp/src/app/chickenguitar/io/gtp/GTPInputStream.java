package app.chickenguitar.io.gtp;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;

import app.chickenguitar.io.base.TGFileFormatException;
import app.chickenguitar.io.base.TGSongReader;
import app.chickenguitar.io.base.TGSongReaderHandle;
import app.chickenguitar.song.models.TGSong;

public abstract class GTPInputStream extends GTPFileFormat implements TGSongReader{

	private GTPFileFormatVersion version;
	private GTPFileFormatVersion[] versions;
	private InputStream stream;

	public GTPInputStream(GTPSettings settings, GTPFileFormatVersion[] versions){
		super(settings);
		this.versions = versions;
	}

	public abstract TGSong readSong() throws TGFileFormatException;

	public void read(TGSongReaderHandle handle) throws TGFileFormatException {
		try {
			this.version = null;
			this.stream = handle.getInputStream();
			this.init(handle.getFactory());

			handle.setSong(this.readSong());

			new GTPSongNormalizer(handle.getFactory(), handle.getSong()).process();
		} catch (TGFileFormatException tgFormatException) {
			throw tgFormatException;
		} catch (Throwable throwable) {
			throw new TGFileFormatException(throwable);
		}
	}

	protected GTPFileFormatVersion getVersion(){
		return this.version;
	}

	protected void readVersion() throws IOException {
		this.version = new GTPFileFormatDetector(this.versions).getFileFormatVersion(this.stream);
		if( this.version == null || !this.version.getFileFormat().equals(this.getFileFormat())) {
			this.close();

			throw new GTPFormatException("Unsupported Version");
		}
	}

	protected int read() throws IOException {
		return this.stream.read();
	}

	protected int read(byte[] bytes) throws IOException {
		return this.stream.read(bytes);
	}

	protected int read(byte[] bytes,int off,int len) throws IOException {
		return this.stream.read(bytes,off,len);
	}

	protected void skip(int bytes) throws IOException{
		this.stream.read(new byte[bytes]);
	}

	protected int readUnsignedByte() throws IOException {
		return (this.stream.read() & 0xff);
	}

	protected byte readByte() throws IOException {
		return ((byte)this.stream.read());
	}

	protected boolean readBoolean() throws IOException {
		return (this.stream.read() == 1);
	}

	protected int readInt() throws IOException {
		byte[] bytes = new byte[4];
		this.stream.read(bytes);
		return ((bytes[3] & 0xff) << 24) | ((bytes[2] & 0xff) << 16) | ((bytes[1] & 0xff) << 8) | (bytes[0] & 0xff);
	}

	protected long readLong() throws IOException {
		byte[] bytes = new byte[8];
		this.stream.read(bytes);
		return ((long) (bytes[7] & 0xff) << 56) | ((long) (bytes[6] & 0xff) << 48) | ((long) (bytes[5] & 0xff) << 40) | ((long) (bytes[4] & 0xff) << 32) |
			   ((long) (bytes[3] & 0xff) << 24) | ((long) (bytes[2] & 0xff) << 16) | ((long) (bytes[1] & 0xff) << 8) | (bytes[0] & 0xff);
	}

	protected String readString(int size, int len, String charset) throws IOException{
		byte[] bytes = new byte[ (size > 0 ? size : len ) ];
		this.stream.read(bytes);
		return newString(bytes,(len >= 0 && len <= bytes.length ? len : size ), charset);
	}

	protected String readString(int length, String charset) throws IOException{
		return readString(length, length, charset);
	}

	protected String readString(int length) throws IOException{
		return readString(length, getSettings().getCharset());
	}

	protected String readStringInteger(String charset) throws IOException {
		return readString( readInt(), charset);
	}

	protected String readStringInteger() throws IOException {
		return readStringInteger( getSettings().getCharset() );
	}

	protected String readStringByte(int size, String charset) throws IOException {
		return readString( size, readUnsignedByte(), charset);
	}

	protected String readStringByte(int size) throws IOException {
		return readStringByte( size, getSettings().getCharset() );
	}

	protected String readStringByteSizeOfByte(String charset) throws IOException {
		return readStringByte( (readUnsignedByte() - 1), charset);
	}

	protected String readStringByteSizeOfByte() throws IOException {
		return readStringByteSizeOfByte( getSettings().getCharset() );
	}

	protected String readStringByteSizeOfInteger(String charset) throws IOException {
		return readStringByte( (readInt() - 1), charset);
	}

	protected String readStringByteSizeOfInteger() throws IOException {
		return readStringByteSizeOfInteger( getSettings().getCharset() );
	}

	/**
	 * T74: doc chuoi trong tep Guitar Pro - thu UTF-8 TRUOC, roi moi den bang ma cu.
	 *
	 * Tep do CHINH app nay ghi ra (tu ban co sua T74) la UTF-8, nen phai doc
	 * UTF-8 thi tieng Viet moi con nguyen. Tep cu - do Guitar Pro tren Windows
	 * hay do chinh app nay ghi TRUOC khi sua - la bang ma mot byte
	 * (ISO-8859-15 / cp1252): chuoi do gan nhu luon KHONG hop le trong UTF-8,
	 * nen phep thu ben duoi se that bai va roi xuong nhanh cu. Nho vay sua nay
	 * khong lam hong bat cu tep cu nao.
	 *
	 * Phai dung CharsetDecoder voi REPORT: `new String(bytes, UTF_8)` am tham
	 * doi byte hong thanh U+FFFD chu khong bao loi, nen khong phan biet duoc
	 * "that su la UTF-8" voi "rac".
	 */
	private String newString(byte[] bytes, int length, String charset) {
		try {
			CharsetDecoder decoder = Charset.forName(DEFAULT_TG_CHARSET).newDecoder();
			decoder.onMalformedInput(CodingErrorAction.REPORT);
			decoder.onUnmappableCharacter(CodingErrorAction.REPORT);
			return decoder.decode(ByteBuffer.wrap(bytes, 0, length)).toString();
		} catch (Throwable e) {
			// Khong phai UTF-8 -> tep cu, doc tiep bang bang ma cau hinh.
		}
		try {
			return new String(bytes, 0, length, charset);
		} catch (Throwable e) {
			e.printStackTrace();
		}
		return new String(bytes, 0, length);
	}

	protected void close() throws IOException{
		this.stream.close();
	}
}
