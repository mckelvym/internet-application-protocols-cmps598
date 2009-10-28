import java.util.Enumeration;
import java.util.Hashtable;
import org.apache.log4j.Logger;



/**
 * *Class that handles a client connection and returns email data.
 * @author dallas
 *
 */
public class POP3Handler implements ITcpListener, IEmailProtocol {
	
	static Logger log = Logger.getLogger("POP3Handler");
	static POP3Responses pop3Response;
	protected ITcp tcp;
	protected IEmailDatabase db;
	private int markedBoxSize;
	private int virtualBoxSize;
	Hashtable<String, POP3Client> clients;
	
	
	public POP3Handler() {
		clients = new Hashtable<String, POP3Client>();
		
	}
	
	/**
	 * Get the client info for the specified client id. Puts a new info structure
	 * if it doesn't exist.
	 * @param clientId Id of client.
	 * @return The client info for the specified client id. Puts a new info structure
	 * if it doesn't exist.
	 */
	protected POP3Client getClient(String clientId){
		if (!clients.containsKey(clientId)){
			clients.put(clientId, new POP3Client(clientId, tcp, db));
		}
		return clients.get(clientId);
	}
	

	/* (non-Javadoc)
	 * @see ITcpObserver#DataReceived(java.lang.String, java.lang.String)
	 */
	public void DataReceived(String clientId, String data) {
		
		POP3Client client = this.getClient(clientId);
		log.debug("Data received for " + clientId + ": " + data);

		if(client.state == POP3Client.State.AUTHORIZATION){
			POP3Command cmd = POP3Command.parseCommand(data);
			log.debug("Command Type: " + cmd.getCommandTypeAsString(cmd.getCommandType()));
			switch(cmd.getCommandType()){
			case USER:
					if(validArg(cmd) && userExists(cmd.getArgument(0)))
					{
						client.validUser = true;
						client.user = cmd.getArgument(0);
						client.send(POP3Responses.UserPositive());
						log.debug("User attempting login: " + cmd.getArgument(0));
					}
					else
					{
						client.validUser = false;
						client.send(POP3Responses.UserNegative(cmd.getArgument(0)));
						log.debug("User not found " + cmd.getArgument(0));
					}
					return;
					
			case PASS:
					if(validArg(cmd) && client.validUser)
					{
						client.validPass = true;
						client.send(POP3Responses.PassPositive());
						client.state = POP3Client.State.TRANSACTION;
						log.debug("User logged in: " + client.user);
					}
					else
					{
						client.validPass = false;
						log.debug("User not logged in: " + client.user);
						client.send(POP3Responses.PassNegative());
					}
					return;
			case QUIT:
					client.send(POP3Responses.QuitPositive());
					client.disconnect();
					log.debug("QUIT issued during Authorization state for: " + clientId);
					return;
					
			case ERROR:
			case STAT:
			case LIST:
			case NOOP:
			case RETR:
					client.send(POP3Responses.ErrorMessage());
					log.debug("Erroneous request.");
					return;
			}
			
		}
		if(client.state == POP3Client.State.TRANSACTION){
			POP3Command cmd = POP3Command.parseCommand(data);
			switch(cmd.getCommandType()){
			case STAT:
					client.numMsgs = db.GetNumMessages(client.user);
					markedBoxSize = 0;
					for(int i=0; i<client.markedMail.size(); i++)
						markedBoxSize += Integer.parseInt(db.GetProperties(client.user,client.markedMail.get(i)));
					client.boxSize = db.BoxSize(client.user);
					virtualBoxSize = Integer.parseInt(client.boxSize) - markedBoxSize;
					client.send(POP3Responses.StatPositive(Integer.toString(client.numMsgs - client.markedMail.size()), Integer.toString(virtualBoxSize)));
					log.debug("STAT requested for: " + client.user);
					return;
			case LIST:
					if(validArg(cmd))
					{
						client.mailId   = client.indexer.get(cmd.getArgument(0));
						if(client.markedMail.contains(client.mailId) || !db.MailExists(client.user, client.mailId))
						{
							client.send(POP3Responses.ListNegative(client.mailId));
							log.debug("LIST requested for: " + client.user);
						}
						else
						{
						client.mailSize = db.GetProperties(client.user, client.mailId);
						client.send(POP3Responses.ListPositive(client.mailId, client.mailSize));
						log.debug("LIST requested for: " + client.user);
						return;
						}
					}
					else
					{					
						client.numMsgs = db.GetNumMessages(client.user);
					    markedBoxSize = 0;
						for(int i=0; i<client.markedMail.size(); i++)
							markedBoxSize += Integer.parseInt(db.GetProperties(client.user,client.markedMail.get(i)));
						client.boxSize = db.BoxSize(client.user);
						virtualBoxSize = Integer.parseInt(client.boxSize) - markedBoxSize;
						String[] msgIDs = db.ListMail(client.user);
						log.debug("ENTERING LIST 4 LOOP");
						for(int i = 0; i < client.numMsgs; i++)
						{	
						 log.debug("IN THE LOOP "+msgIDs[i]);
						 if(!client.markedMail.contains(msgIDs[i]))
						 {
							 client.indexer.put(Integer.toString(i+1), msgIDs[i]);
						  client.mailPairs.add(new MailPair(Integer.toString(i+1), msgIDs[i], db.GetProperties(client.user, msgIDs[i])));
						 }
						}
						log.debug("OUT OF THE LOOP");
					    client.send(POP3Responses.ListPositive(client.numMsgs-client.markedMail.size(), 
					    		Integer.toString(virtualBoxSize), client.mailPairs));
					    log.debug("LIST requested for: " + client.user);
						return;
					}
			case RETR:
				    if(validArg(cmd) && Integer.parseInt(cmd.getArgument(0)) >= 1 &&
				       Integer.parseInt(cmd.getArgument(0))<=db.GetNumMessages(client.user)){
				    	log.debug("in 1st if");
					    client.mailId   = client.indexer.get(cmd.getArgument(0));
					    
					    if(!client.markedMail.contains(client.mailId) && 
					    		db.MailExists(client.user,client.mailId))
					      {
					       log.debug("in 2nd if");
					       client.mailId   = client.indexer.get(cmd.getArgument(0));
					  	   client.mailSize = db.GetProperties(client.user, client.mailId);
						   client.message  = db.RetrieveMail(client.user, client.mailId);
						   client.send(POP3Responses.RetrPositive(client.mailId, client.message));
						   log.debug("RETR requested for: " + client.user);
					      }
					    else
					      { log.debug("in 2nd else");
						   client.send(POP3Responses.RetrNegative(cmd.getArgument(0)));
						  }
					  }
					else
					{	log.debug("in 1st else");
						client.send(POP3Responses.RetrNegative(cmd.getArgument(0)));
						log.debug("RETR denied for: " + client.user);
					}
					return;

			case DELE:
					if(validArg(cmd)  && client.markedMail.contains(client.indexer.get(cmd.getArgument(0))))
					{
						client.send(POP3Responses.DeleNegative(client.indexer.get(cmd.getArgument(0))));
						log.debug("DELE denied for: " + client.user);
					}
					else
					{
						if(validArg(cmd)  && db.MailExists(client.user,client.indexer.get(cmd.getArgument(0))))
						{	
						  client.markedMail.add(client.indexer.get(cmd.getArgument(0)));
						  client.send(POP3Responses.DelePositive(client.indexer.get(cmd.getArgument(0))));
						  log.debug("DELE requested for: " + client.user);
						}
						else 
						  {
							client.send(POP3Responses.DeleNegative(client.indexer.get(cmd.getArgument(0))));
							log.debug("DELE denied for: " + client.user);
						  }
					}
					return;
					
			case RSET:
					client.markedMail.clear();
					client.send(POP3Responses.RsetPositive());
					log.debug("RSET requested for: " + client.user);
					return;
					
			case NOOP:
					client.send(POP3Responses.NoopPositive());
					log.debug("NOOP requested for: " + client.user);
					return;
					
			case QUIT:
					while(!client.markedMail.isEmpty())
					{
						db.DeleteMail(client.user, (String) client.markedMail.poll());
					}
					client.markedMail.clear();
					client.send(POP3Responses.QuitPositive());
					client.disconnect();
					log.debug("QUIT requested for: " + client.user);
					return;
					
			case USER:
					client.send(POP3Responses.ErrorMessage());
					log.debug("Erroneous request for: " + client.user);
					return;
					
			case PASS:
				client.send(POP3Responses.ErrorMessage());
				log.debug("Erroneous request for: " + client.user);
				return;	
				
			case ERROR:
					client.send(POP3Responses.ErrorMessage());
					log.debug("Erroneous request for: " + client.user);
					return;
			}
		}
	}

	/* (non-Javadoc)
	 * @see ITcpObserver#ClientConnected(java.lang.String)
	 */
	public void ClientConnected(String clientId) {
		System.out.println("CLIENT: " + clientId);
		POP3Client client = this.getClient(clientId);
		log.debug("Client connected: " + clientId);
		client.initState();			
        }

	/* (non-Javadoc)
	 * @see IEmailProtocol#GetPort()
	 */
	public int GetPort() {
		// TODO Auto-generated method stub
		return 8081;
	}

	/* (non-Javadoc)
	 * @see IEmailProtocol#Initialize(ITcp, IEmailDatabase)
	 */
	public void Initialize(ITcp tcp, IEmailDatabase db) {
		this.tcp = tcp;
		this.db  = db;
		this.tcp.SetTcpListener(this);
		log.debug("Initialized.");
	}

	/* (non-Javadoc)
	 * @see IEmailProtocol#Stop()
	 */
	public void Stop() {
		Enumeration<POP3Client> clientList = clients.elements();
		while (clientList.hasMoreElements()){
			clientList.nextElement().stop();
		} 
	}

	
	protected boolean userExists(String user){
		if(db.UserExists(user)) return true;
		else return false;
	}

	
	protected boolean validArg(POP3Command args){
		if(args.hasArguments() && args.numberOfArguments()==1)
		{return true;}
		else {return false;}
	}
	
	
}
