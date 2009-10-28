import java.util.List;
import java.util.Vector;
import org.apache.log4j.Logger;

/**
 * Holds data relevant to a particular client connection.
 * @author mark	 *
 */
public class SMTPClient{
	static Logger log = Logger.getLogger("SMTPClient");
	public enum State {SESSION_BAD, SESSION_READY, CLIENT_READY, MAIL_FROM, MAIL_TO, MAIL_DATA};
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
	 * Also known as "TO:"
	 */
	public List<String> forwardPaths;
	/**
	 * Also known as "FROM:"
	 */
	public String reversePath;
	/**
	 * Mail contents.
	 */
	public String messageBuffer;
	/**
	 * State that the server is currently in.
	 */
	public State state;
	
	/**
	 * Useless.
	 */
	@SuppressWarnings("unused")
	private SMTPClient(){}
	
	/**
	 * Create structure for the specified client.
	 * @param clientId
	 */
	public SMTPClient(String clientId, ITcp tcp, IEmailDatabase db){
		id = clientId;
		this.tcp = tcp;
		this.db = db;
		this.initState();
	}
	
	/**
	 * Clear forwardPath, reversePath, and messageBuffer.
	 */
	public void clearBuffers(){
		forwardPaths = new Vector<String>();
		reversePath = new String();
		messageBuffer = new String();	
	}
	
	/**
	 * Clears buffers and sets state to CLIENT_READY
	 */
	public void resetState(){
		log.debug("Resetting state to CLIENT_READY: " + id);
		clearBuffers();
		state = State.CLIENT_READY;
	}
	
	/**
	 * Clears buffers and sets state to SESSION_READY.
	 */
	public void initState(){
		log.debug("Initializing state to SESSION_READY: " + id);
		clearBuffers();
		state = State.SESSION_READY;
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
		this.send(SmtpResponses.shutdown());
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