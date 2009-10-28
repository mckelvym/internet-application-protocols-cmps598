import java.net.UnknownHostException;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;
import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;
import org.apache.log4j.Logger;

/**
 * Class that handles a client connection and saves email data.
 * @author mark
 */
public class SMTPHandler implements ITcpListener, IEmailProtocol, Runnable {

	/**
	 * List of client ids and state information.
	 */
	Hashtable<String, SMTPClient> clients;
	
	/**
	 * States the server can be in.
	 * @author mark
	 */
	static Logger log = Logger.getLogger("SMTPHandler");
	
	/**
	 * Handle to tcp interface.
	 */
	protected ITcp tcp;
	/**
	 * Handle to message storing database.
	 */
	protected IEmailDatabase db;
		
	/**
	 * Calls initState().
	 */
	public SMTPHandler() {
		clients = new Hashtable<String, SMTPClient>();
		new Thread(this).start();
	}

	/**
	 * Get the client info for the specified client id. Puts a new info structure
	 * if it doesn't exist.
	 * @param clientId Id of client.
	 * @return The client info for the specified client id. Puts a new info structure
	 * if it doesn't exist.
	 */
	protected SMTPClient getClient(String clientId){
		if (!clients.containsKey(clientId)){
			clients.put(clientId, new SMTPClient(clientId, tcp, db));
		}
		return clients.get(clientId);
	}
	
	/* (non-Javadoc)
	 * @see ITcpObserver#DataReceived(java.lang.String, java.lang.String)
	 */
	public void DataReceived(String clientId, String data){
		SMTPClient client = this.getClient(clientId);
		log.debug("Data received for " + clientId + ": " + data);

		/**
		 * Session may be bad for several reasons, but currently only if local hostname cannot be determined
		 * at connect-time.
		 */
		if (client.state == SMTPClient.State.SESSION_BAD)
		{
			log.debug("Bad session.");
			client.send(SmtpResponses.badSequence());
			return;
		}
		
		/**
		 * This state is a special state and we should not accept any other commands until [CRLF].[CRLF] is found.
		 * If the end of message is detected and is successfully sent, then new state is CLIENT_READY.
		 */
		if (client.state == SMTPClient.State.MAIL_DATA){
			/**
			 * Assume that the data handed has been parsed according to [CRLF] and not just [LF].
			 */
			if (data.equals(".")){
				log.debug("Detected end of mail data.");
				/**
				 * FIXME This may be an error of problems due to end of line [CRLF].
				 */
				String invalidUsers = new String();
				List<String> userIds = new Vector<String>();
				List<String> externalMail = new Vector<String>();
				String mailId;
				String receivedHeader;
				
				/**
				 * Even though the list has already been verified, I will do it again here.
				 */
				for (int i = 0; i < client.forwardPaths.size(); i++){
					String userId = client.forwardPaths.get(i).split("@")[0];
					String domain = client.forwardPaths.get(i).split("@")[1];
					try {
						if (domain.equals(SmtpResponses.getHostname()) && !this.userExists(userId)){
							log.debug("Invalid user detected: " + userId);
							invalidUsers += userId + " ";
						}
						
						if (domain.equals(SmtpResponses.getHostname()))
							userIds.add(userId);
						else
							externalMail.add(client.forwardPaths.get(i));
					} catch (UnknownHostException e) {
						log.fatal(e.getMessage());
					}
				}
				if (invalidUsers.length() > 0){
					client.send(SmtpResponses.userUnknown(invalidUsers));
					client.initState();	
					return;
				}
				
				mailId = SmtpResponses.getMailId();
				log.debug("Mail ID to be used: " + mailId);
				try {
					receivedHeader = this.generateReceivedHeader(mailId);
				} catch (UnknownHostException e) {
					client.send(SmtpResponses.internalError());
					return;
				}
				log.debug("Received header to be used: " + receivedHeader);
				for (int i = 0; i < userIds.size(); i++){
					log.debug("Writing mail for user: " + userIds.get(i));
					this.db.WriteMail(userIds.get(i), receivedHeader + client.messageBuffer, mailId);
				}
				for (int i = 0; i < externalMail.size(); i++){
					log.debug("Sending external mail: " + externalMail.get(i));
					SMTPMessage msg = new SMTPMessage(externalMail.get(i), client.reversePath, receivedHeader + client.messageBuffer);
					try {
//						new SMTPRelay(SmtpResponses.getMX(msg.getForwardDomain()), 25, msg).start();
						new SMTPRelay(SmtpResponses.getMX("cacs.louisiana.edu"), 25, msg).start();
					} catch (Exception e) {
						client.send(SmtpResponses.relayError());
					}
				}
				client.resetState();
				client.send(SmtpResponses.commandOk());
				return;
			}
			else{
				log.debug("Adding line to message data: " + data);
				/**
				 * FIXME This may be an error of problems due to end of line [CRLF].
				 */
				if (client.messageBuffer.length() == 0)
					client.messageBuffer = data;
				else
					client.messageBuffer += "\r\n" + data;	
				return;				
			}
		}
		
		SmtpCommand cmd = SmtpCommand.parseCommand(data);
		switch(cmd.getCommandType()){
		case EHLO:
			/**
			 * Does not change state. Command is responded with not recognized.
			 */
			client.send(SmtpResponses.notRecognized());
			return;
		case HELO:
			/**
			 * Client has "authenticated" that they are from a certain domain.
			 * Does not care what "domain" argument looks like, only that it exists.
			 * 
			 * If successful, new state is CLIENT_READY.
			 */
			if (cmd.hasArguments()){
				client.resetState();
				try {
					client.send(SmtpResponses.greeting());
				} catch (UnknownHostException e) {
					client.send(SmtpResponses.greetingFallback());
				}
			}
			else{
				client.send(SmtpResponses.domainRequired());				
			}
			return;
		case MAIL:
			/**
			 * Used to set the reverse path for the mail.
			 * Must be coming from the CLIENT_READY state, where no
			 * current MAIL transaction is currently happening.
			 * Arguments should be of form:
			 * FROM:localpart@domain.com
			 * 
			 * If successful, new state is MAIL_FROM.
			 */
			if (client.state == SMTPClient.State.CLIENT_READY){				
				if (cmd.hasArguments() && cmd.numberOfArguments() == 1 &&
						cmd.getArguments().toLowerCase().startsWith("from:")){
					/**
					 * Arg is of form at least similar to:
					 * From:localpart@domain.com 
					 */
					String tokens[] = cmd.getArguments().split(":");
					if (tokens.length == 2){
						/**
						 * Two tokens have been generated, split around ':'
						 */
						InternetAddress addr = null;
						try {
							addr = new InternetAddress(tokens[1], true);
						} catch (AddressException e) {
							client.send(SmtpResponses.notRecognized());
							return;
						}
						/**
						 * Store mail address and respond "Ok" to user.
						 */
						client.reversePath = addr.getAddress();
						client.state = SMTPClient.State.MAIL_FROM;
						log.debug("State: MAIL_FROM. Reverse address: " + client.reversePath);
						client.send(SmtpResponses.commandOk());
					}
					else{
						/**
						 * There were not two tokens generated when arg was split around ':'
						 */
						client.send(SmtpResponses.syntaxError());
					}					
				}
				else{
					/**
					 * Arg(s) is not of form at least similar to:
					 * From:localpart@domain.com
					 */					
					client.send(SmtpResponses.syntaxError());
				}
			}
			else{
				/**
				 * Coming from an incorrect state.
				 */
				client.send(SmtpResponses.badSequence());
			}
			return;
		case RCPT:
			/**
			 * Used to append recipients to the list.
			 * May be in MAIL_FROM state or MAIL_TO state.
			 * Arguments should be of form:
			 * TO:localpart@domain.com
			 * 
			 * If successful, new state is MAIL_TO.
			 */
			if (client.state == SMTPClient.State.MAIL_FROM ||
					client.state == SMTPClient.State.MAIL_TO){
				if (cmd.hasArguments() && cmd.numberOfArguments() == 1 &&
						cmd.getArguments().toLowerCase().startsWith("to:")){
					/**
					 * Arg is of form at least similar to:
					 * From:localpart@domain.com 
					 */
					String tokens[] = cmd.getArguments().split(":");
					if (tokens.length == 2){
						/**
						 * Two tokens have been generated, split around ':'
						 */
						InternetAddress addr = null;
						try {
							addr = new InternetAddress(tokens[1], true);
						} catch (AddressException e) {
							client.send(SmtpResponses.notRecognized());
							return;
						}
						/**
						 * Store mail address and respond "Ok" to user if valid domain and user.
						 */
						tokens = addr.getAddress().split("@");
						try {
							if (!this.userExists(tokens[0]) &&
									tokens[1].equals(SmtpResponses.getHostname())){
								log.debug("Address supplied: " + addr.getAddress());
								client.send(SmtpResponses.undeliverableAddress());
							}
							else{
								client.forwardPaths.add(addr.getAddress());
								client.state = SMTPClient.State.MAIL_TO;
								log.debug("State: MAIL_TO. Added forward address: " + addr.getAddress());
								client.send(SmtpResponses.commandOk());
							}
						} catch (UnknownHostException e) {
							client.send(SmtpResponses.syntaxError());
						}						
					}
					else{
						/**
						 * There were not two tokens generated when arg was split around ':'
						 */
						client.send(SmtpResponses.syntaxError());
					}	
				}
				else{
					/**
					 * Arg(s) is not of form at least similar to:
					 * From:localpart@domain.com
					 */					
					client.send(SmtpResponses.syntaxError());
				}
			}
			else{
				/**
				 * Coming from an incorrect state.
				 */
				client.send(SmtpResponses.badSequence());
			}
			return;
		case DATA:
			/**
			 * Enter mail data state, if coming from correct state and no arguments.
			 * 
			 * If successful, new state is MAIL_DATA.
			 */
			if (client.state == SMTPClient.State.MAIL_TO){
				if (cmd.hasArguments()){
					client.send(SmtpResponses.syntaxError());
				}
				else{
					client.state = SMTPClient.State.MAIL_DATA;
					log.debug("State: MAIL_DATA.");
					client.send(SmtpResponses.mailDataBegin());
				}
			}
			else{
				client.send(SmtpResponses.badSequence());
			}
			return;
		case RSET:
			/**
			 * Reset state tables. New state is CLIENT_READY.
			 */
			client.send(SmtpResponses.commandOk());
			client.resetState();
			return;
		case NOOP:
			/**
			 * Does not change state, used to get response from server.
			 */
			client.send(SmtpResponses.commandOk());
			return;
		case QUIT:
			/**
			 * Clear buffers, send response to user, disconnect socket.
			 */
			client.send(SmtpResponses.disconnect());
			client.disconnect();
			return;
		case VRFY:
			/**
			 * Does not change state. Used to verify a user's address.
			 */
			if (cmd.hasArguments()){
				String userId = cmd.getArgument(0);
				if (this.userExists(userId)){
					try {
						client.send(SmtpResponses.userAddress(userId));
					} catch (UnknownHostException e) {
						client.send(SmtpResponses.userAddressUnverified());
					}
				}
				else{
					client.send(SmtpResponses.userUnknown(userId));
				}
			}
			else{
				client.send(SmtpResponses.syntaxError());
			}
			return;
		case EXPN:
			/**
			 * Used for expanding addresses, but is not implemented here.
			 * Does not change state.
			 */
			client.send(SmtpResponses.notImplemented());
			return;
		case HELP:
			client.send(SmtpResponses.notImplemented());
			return;
		case ERROR:
			/**
			 * Does not change state. For all unrecognized commands.
			 */
			client.send(SmtpResponses.notRecognized());
			return;
		}
	}
	
	/* (non-Javadoc)
	 * @see ITcpObserver#ClientConnected(java.lang.String)
	 */
	public void ClientConnected(String clientId){
		System.out.println("CLIENT: " + clientId);
		SMTPClient client = this.getClient(clientId);
		log.debug("Client connected: " + clientId);
		try {
			client.initState();
			client.send(SmtpResponses.serverOk());
		} catch (UnknownHostException e) {
			client.state = SMTPClient.State.SESSION_BAD;
			client.send(SmtpResponses.serverBusy("cannot determine local hostname."));
		}
	}

	/* (non-Javadoc)
	 * @see IEmailProtocol#GetPort()
	 */
	public int GetPort() {
		return 8080;
	}

	/* (non-Javadoc)
	 * @see IEmailProtocol#Initialize(ITcp, IEmailDatabase)
	 */
	public void Initialize(ITcp tcp, IEmailDatabase db) {
		this.tcp = tcp;
		this.db = db;
		this.tcp.SetTcpListener(this);
		log.debug("Initialized.");
	}

	/* (non-Javadoc)
	 * @see IEmailProtocol#Stop()
	 */
	public void Stop() {
		Enumeration<SMTPClient> clientList = clients.elements();
		while (clientList.hasMoreElements()){
			clientList.nextElement().stop();
		}
	}
	
	/**
	 * Generate the "Received:" header for the email. Attempts to get the IP address of this host and generates a mail
	 * ID based on time in millis.
	 * @param mailId The unique mail id that this mail will be stored under.
	 * @return The formatted header to be prepended to the mail message.
	 * @throws UnknownHostException If the local host address cannot be determined.
	 */
	protected String generateReceivedHeader(String mailId) throws UnknownHostException{
		/**
		 * FIXME This may be an error of problems due to end of line [CRLF].
		 */
		return "Received: by " + SmtpResponses.getIPAddress() 
			+ " with SMTP id " + mailId + "; " + SmtpResponses.getTime() + "\r\n";
	}
		
	/**
	 * Debugging wrapper for db.UserExists().
	 * @param userId 
	 * @return db.UserExists(userId)
	 */
	protected boolean userExists(String userId){
		log.debug("Checking if user exists: " + userId);
		return db.UserExists(userId);
	}

	public void run() {
		while (true){
			try {
				new SMTPMessageQueue();
			} catch (Exception e) {
				log.error(e.getMessage());
			}
			try {
				Thread.sleep(60000);
			} catch (InterruptedException e) {
				log.error(e.getMessage());
			}
		}
		
	}
}
