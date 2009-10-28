
import java.util.Hashtable;
import java.util.LinkedList;

import org.apache.log4j.Logger;


/**
 * Holds data relevant to a particular client connection.
 * @author mark	 *
 */
public class POP3Client{
	static Logger log = Logger.getLogger("POP3Client");
	public enum State { AUTHORIZATION, TRANSACTION};
	protected boolean validUser;
	protected boolean validPass;
	protected String user;
	protected LinkedList<String>   markedMail = new LinkedList<String>();
	protected LinkedList<MailPair> mailPairs  = new LinkedList<MailPair>();
	protected String mailSize;
	protected String boxSize;
	protected String mailId;
	protected String message;
	protected POP3Responses POP3Response;
	protected int    numMsgs;
	protected Hashtable<String,String> indexer;
	/**
	 * Handle to tcp interface.
	 */
	protected ITcp tcp;
	/**
	 * Handle to message storing database.
	 */
	protected IEmailDatabase db;
	/**
	 * The ID of this client (used for ITcp).
	 */
	public String id;
	
	/**
	 * State that the server is currently in.
	 */
	public State state;
	
	/**
	 * Useless.
	 */
	@SuppressWarnings("unused")
	private POP3Client(){}
	
	/**
	 * Create structure for the specified client.
	 * @param clientId
	 */
	public POP3Client(String clientId, ITcp tcp, IEmailDatabase db){
		id = clientId;
		this.tcp = tcp;
		this.db = db;
		this.initState();
		this.send(POP3Responses.PositiveServerReady());
	}
	

	
	/**
	 * Clears buffers and sets state to AUTHORIZATION
	 * identical to initState() for the time being
	 */
	public void resetState(){
		log.debug("Resetting state to AUTHORIZATION: " + id);
		state = State.AUTHORIZATION;
		validUser = false;
		validPass = false;
		user = null;
	}
	
	/**
	 * Clears buffers and sets state to AUTHORIZATION.
	 */
	public void initState(){
		log.debug("Initializing state to AUTHORIZATION: " + id);
		state = State.AUTHORIZATION;
		validUser = false;
		validPass = false;
		user = null;
		indexer = new Hashtable <String,String>();
		
	}
	
	/**
	 * Debugging wrapper for tcp.Send()
	 * @param message The message to send.
	 */
	public void send(String message){
		log.debug("Sending " + id + ": " + message);
		tcp.Send(message, id);
	}
	
	public void stop(){
		this.send(POP3Responses.QuitPositive());
		this.disconnect();
	}
	
	/**
	 * Debugging wrapper for tcp.DisconnectClient()
	 */
	public void disconnect(){
		log.debug("Disconnecting client: " + id);
		tcp.DisconnectClient(id);
	}
}
