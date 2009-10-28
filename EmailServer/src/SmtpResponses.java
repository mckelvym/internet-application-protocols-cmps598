import java.net.InetAddress;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import org.apache.log4j.Logger;
import org.xbill.DNS.Address;
import org.xbill.DNS.Lookup;
import org.xbill.DNS.MXRecord;
import org.xbill.DNS.Record;
import org.xbill.DNS.Type;

/**
 * Standard responses that can be given to the client, and also some supporting methods.
 * @author mark
 */
public class SmtpResponses {
	/**
	 * Hostname the server is running on.
	 */
	protected static String hostname = null;
	static Logger log = Logger.getLogger("SMTPHandler");
	
	/**
	 * @return 503 code.
	 */
	public static String badSequence(){
		return "503 Bad sequence of commands.";
	}

	/**
	 * @return 250 code.
	 */
	public static String commandOk(){
		return "250 Ok.";
	}

	/**
	 * @return 221 code.
	 */
	public static String disconnect(){
		return "221 Closing connection.";
	}

	/**
	 * @return 501 code.
	 */
	public static String domainRequired(){
		return "501 Domain address required.";
	}

	/**
	 * Determine the hostname that the server is running on.
	 * @return The hostname that the server is running on.
	 * @throws UnknownHostException
	 */
	public static String getHostname() throws UnknownHostException{
		if (SmtpResponses.hostname == null)
			SmtpResponses.hostname = InetAddress.getLocalHost().getHostName();			
		return SmtpResponses.hostname;
	}

	/**
	 * Determine the IP address that the serer is running on.
	 * @return The IP address that the serer is running on.
	 * @throws UnknownHostException
	 */
	public static String getIPAddress() throws UnknownHostException{
		return InetAddress.getLocalHost().getHostAddress();		
	}

	/**
	 * Generates a unique mail identifier for this system based on milliseconds.
	 * @return A unique mail identifier for this system.
	 */
	public static String getMailId(){
		return Long.toString(Calendar.getInstance().getTimeInMillis());
	}

	/**
	 * Get MX record for given domain.
	 * @param domain Domain name to lookup.
	 * @return IP address for an MX record on the given domain.
	 * @throws Exception
	 */
	public static String getMX(String domain) throws Exception{
		Record [] records = new Lookup(domain, Type.MX).run();
		if (records.length > 0)
			return Address.getByName(((MXRecord) records[0]).getTarget().toString()).getHostAddress();
		else
			throw new Exception("Couldn't get IP of MX host.");		
	}
	
	/**
	 * @return The standard format date used in mail headers.
	 */
	public static String getTime(){
		return new SimpleDateFormat("EEE',' dd MMM yyyy HH':'mm':'ss Z").format(Calendar.getInstance().getTime());
	}

	/**
	 * @return 250 code.
	 * @throws UnknownHostException
	 */
	public static String greeting() throws UnknownHostException{
		return "250 " + SmtpResponses.getHostname() + " Hello there.";
	}

	/**
	 * @return 250 code.
	 */
	public static String greetingFallback(){
		return "250 UnknownHost Ready.";
	}

	/**
	 * @return 550 code. Unlikely that this method should be called/used.
	 */
	public static String internalError(){
		return "550 Internal error.";
	}
	
	/**
	 * @return 354 code.
	 */
	public static String mailDataBegin(){
		return "354 Enter mail with '.' on line by itself.";
	}

	/**
	 * @return 502 code.
	 */
	public static String notImplemented(){
		return "502 Command not implemented.";
	}

	/**
	 * @return 500 code.
	 */
	public static String notRecognized(){
		return "500 Not recognized.";
	}
	
	/**
	 * @return 550 code. 
	 */
	public static String relayError(){
		return "550 Relay error.";
	}
	
	/**
	 * @param message The message from the server explaining busy reason.
	 * @return 554 code.
	 */
	public static String serverBusy(String message){
		return "554 Cannot accept connections: " + message;
	}

	/**
	 * @return 220 code.
	 */
	public static String serverOk() throws UnknownHostException{
		return "220 " + SmtpResponses.getHostname() + " Hello world. Ready for action; " 
			+ SmtpResponses.getTime();
	}

	/**
	 * @return 421 code.
	 */
	public static String shutdown(){
		return "421 Server shutting down.";
	}

	/**
	 * @return 501 code.
	 */
	public static String syntaxError(){
		return "501 Syntax error.";
	}

	/**
	 * @return 550 code.
	 */
	public static String undeliverableAddress(){
		return "550 Undeliverable address.";
	}

	/**
	 * @param userName The username to format with the hostname.
	 * @return 250 code.
	 * @throws UnknownHostException
	 */
	public static String userAddress(String userName) throws UnknownHostException{
		return "250 " + userName + "@" + SmtpResponses.getHostname();
	}
	
	/**
	 * @return 252 code.
	 */
	public static String userAddressUnverified(){
		return "252 Unverified.";
	}

	/**
	 * @param userName The username(s) that are unknown.
	 * @return 550 code.
	 */
	public static String userUnknown(String userName){
		return "550 User(s) unknown: " + userName;
	}
}
