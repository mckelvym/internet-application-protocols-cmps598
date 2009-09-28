import org.xbill.DNS.*;


public class Main {

	/**
	 * @param args
	 * @throws TextParseException 
	 */
	public static void main(String[] args) throws TextParseException {
		Record [] records = new Lookup("gmail.com", Type.MX).run();
		for (int i = 0; i < records.length; i++) {
			MXRecord mx = (MXRecord) records[i];
			System.out.println("Host " + mx.getTarget() + " has preference " + mx.getPriority());
		}
	}

}
