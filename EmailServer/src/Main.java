import org.apache.log4j.*;

/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 * 
 * @author troyji
 */
public class Main {

    private static Logger log = Logger.getLogger("EmailServer");
	
    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        //NOTE: Commented temporarily b/c it breaks on OS X
    	if (Daemon.daemonize())
        {
         
            //NOTE: uncomment either the samples server OR the real server
//            RanEmailServerSamples();
            RunEmailServer();

        }
    	else
        {
    		log.fatal("Couldn't daemonize.");
    	}
    }
    
    @SuppressWarnings("empty-statement")
    public static void RanEmailServerSamples()
    {
                    
        //Create a sample email protocol implementation.
        IEmailProtocol myEmailProtocol = new IEmailProtocol()
        {
            ITcp _tcp;
            IEmailDatabase _db;

            public int GetPort() {
                return 5555;
            }

            public void Initialize(ITcp tcp, IEmailDatabase db) {
                _tcp = tcp;
                _db = db;

                _tcp.SetTcpListener(new ITcpListener(){

                    public void DataReceived(String clientId, String data) {
                        System.out.println(clientId + ": " + data);
                        _tcp.Send("server: " + data, clientId);
                    }

                    public void ClientConnected(String clientId) {
                        System.out.println("Client " + clientId + " connected.");
                    }
                });
            }

            public void Stop() {
            }
        };

        //Create a sample IEmailDatabase implementation.
        IEmailDatabase myEmailDatabase = new IEmailDatabase()
        {

            public void WriteMail(String userId, String mailId, String mail) {

            }

            public String[] ListMail(String userId) {
                return null;
            }

            public boolean UserExists(String userId) {
                return true;
            }

            public boolean DeleteMail(String userId, String mailId) {
                return true;
            }

            public String RetrieveMail(String userId, String mailId) {
                return "Some cool email";
            }

            public boolean SetProperties(String userId, String mailId, String properties) {
                return true;
            }

            public String GetProperties(String userId, String mailId) {
                return null;
            }

            public int GetNumMessages(String userId) {
                return 0;
            }

            public String BoxSize(String userId) {
                return "0";
            }

            public boolean MailExists(String userId, String mailid) {
                return false;
            }

        };

        //set up and start the tcp object and initialize the email protocol
        TcpManager manager = new TcpManager(myEmailProtocol.GetPort());
        manager.Start();
        myEmailProtocol.Initialize(manager, myEmailDatabase);

        //wait for server to be shut down
        try
        {
            System.out.println("Press any key to shut down server.");
            while(System.in.read() < 1); //press any key to shut down
        }
        catch(Exception ex) { }

        //Shut everything down nicely
        myEmailProtocol.Stop();
        manager.Stop();
    }
    
    @SuppressWarnings("empty-statement")
    public static void RunEmailServer()
    {

        //Create database.
        IEmailDatabase myEmailDatabase = EmailDatabase.getInstance();

        //Create and start up SMTP objects
        IEmailProtocol smtpProtocol = new SMTPHandler();
        TcpManager smtpTcpManager = new TcpManager(smtpProtocol.GetPort());
        smtpTcpManager.Start();
        smtpProtocol.Initialize(smtpTcpManager, myEmailDatabase);
        
        
        //Create and start up POP3 objects
        IEmailProtocol pop3Protocol = new POP3Handler();
        TcpManager pop3TcpManager = new TcpManager(pop3Protocol.GetPort());
        pop3TcpManager.Start();
        pop3Protocol.Initialize(pop3TcpManager, myEmailDatabase);

        while (!Daemon.isShutdownRequested()){
        	try {
				Thread.sleep(10);
			} catch (InterruptedException e) {
				log.error(e.getMessage());
			}
        }
        
        //wait for server to be shut down
//        try
//        {
//            System.out.println("Press any key to shut down server.");
//            while(System.in.read() < 1); //press any key to shut down
//        }
//        catch(Exception ex) { }

      //Shut everything down nicely
        smtpProtocol.Stop();
        smtpTcpManager.Stop();        
        pop3Protocol.Stop();
        pop3TcpManager.Stop();
    }

}
