import java.io.*;

import org.apache.log4j.Logger;

/**
 * Shameless steal.
 * @author mark
 *
 */
public class SMTPRelay extends Thread{
	SMTPMessage message;
	SMTPRelayConnection connection;
	static Logger log = Logger.getLogger("SMTPRelay");
	
	public SMTPRelay(String address, int port, SMTPMessage message) {
		connection = new SMTPRelayConnection(address, port);
		this.message = message;
	}	
	
	public void run(){
		try {
			log.debug("Relaying message...");
			this.SendMessage();
			message.deleteFromQueue();
		} catch (Exception e) {
			try {
				if (!message.isFromFile())
					message.save(SmtpResponses.getMailId() + ".msgq");
			} catch (IOException e1) {
				log.fatal(e1.getMessage());
			}
		}
	}
	
	public void send(String message){
		log.debug(message);
		connection.write(message);
	}
	
	public void SendMessage() throws Exception {
		if (connection.connect()) {
			try {
				CheckResponse();
				this.send("HELO " + SmtpResponses.getHostname());
	            CheckResponse();
	            this.send("MAIL FROM:" + message.getReversePath());
	            CheckResponse();
	            this.send("RCPT TO:" + message.getForwardPath());
	            CheckResponse();
	            this.send("DATA");
	            CheckResponse();
	            this.send(message.getMessageBuffer());
	            this.send(".");
	            CheckResponse();
	            this.send("QUIT");
			} catch (Exception e) {
				throw new Exception("Couldn't relay message: " + e.getMessage());
	        }
			connection.disconnect();
		}
		else{
			throw new Exception("Couldn't connect to remote host to relay message.");
		}
	}

	private void CheckResponse() throws Exception{
		String response = "";
		boolean failure = false;
		
		try {
			response = connection.read();
			log.debug("Response: " + response);
			String replyNum = response.substring(0,1);

			switch (Integer.parseInt(replyNum)){
	   			//should probably break down some of these and give better answers
	            //to the user. eg: "invalid address" or something?
			case 2:                  //good response
			case 3: break;           //good response
			default: failure = true; //not good response
			}
		} catch (IOException e) {
			throw new Exception("Server gave unexpected reply.");
		}

		if(failure){
			//log bad response
			throw new Exception( response.substring(4,response.length()));
		}
		else{
			;//log good response
		}
	}
}
