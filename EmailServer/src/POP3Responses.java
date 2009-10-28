import java.util.LinkedList;

/**
 * Standard responses that can be given to the client, and also some supporting methods.
 * @author dallas
 * derivation based on mark's SmtpResponses
 */
public class POP3Responses {
	
	/**
	 * @return +OK code.
	 */
	public static String QuitPositive(){
	  return "+OK quit successfull";
	}

	/**
	 * @return -ERR code. Not currently in use.
	 */
	public static String QuitNegative(){
	  return "-ERR some deleted messages may not have been removed"; 
	}

	/**
	 * @return +OK code.
	 */
	public static String UserPositive(){
	  return "+OK user go ahead";
	}

	/**
	 * @return -ERR code. 
	 */
	public static String UserNegative(String username){
	  return "-ERR no mailbox found for "+ username;
	}

	/**
	 * @return +OK code.
	 */
	public static String PassPositive(){
	  return "+OK password valid";
	}

	/**
	 * @return +ERR code.
	 */
	public static String PassNegative(){
	  return "-ERR user not logged in";
	}
	
	/**
	 * @return +OK code.
	 */
	public static String StatPositive(String numMsgs, String boxSize){
	  return "+OK "+ numMsgs + " " + boxSize; 
	}

	/**
	 * @return +OK code.
	 */
	public static String ListPositive(String msgNo, String msgSize){
	  return "+OK "+ msgNo + " " + msgSize;
	}

	/**
	 * @return +OK code.
	 */
	public static String ListPositive(int numMsgs, String boxSize, LinkedList<MailPair> msgData){

	  String returnString ="+OK ";
	  returnString += numMsgs + " (" + boxSize + " octets)";
	  int iterator = msgData.size();
	  for( int i=0; i<iterator; i++)
	  {
        MailPair current = (MailPair) msgData.poll();		  
	    returnString += "\n" + current.mailIndex + " " + current.mailSize; 
	  }
	  returnString += "\r\n.\r"; 
	  return returnString;
	}

	/**
	 * @return -ERR code. 
	 */
	public static String ListNegative(String msgNo){
	  return "-ERR message " + msgNo + " does not exist";
	}

	/**
	 * @return +OK code.
	 */
	public static String RetrPositive(String msgSize, String msg){
	  return "+OK " + msgSize + "\n" + msg +"\r\n.\r";
	}

	/**
	 * @return -ERR code. 
	 */
	public static String RetrNegative(String msgNo){
	  return "-ERR " + msgNo + " does not exist";
	}

	/**
	 * @return +OK code.
	 */
	public static String DelePositive(String msgNo){
	  return "+OK message " + msgNo + " deleted";
	}

	/**
	 * @return -ERR code. 
	 */
	public static String DeleNegative(String msgNo){
	  return "-ERR message " + msgNo + " does not exist or has been marked for deletion";
	}

	/**
	 * @return +OK code.
	 */
	public static String NoopPositive(){
	  return "+OK";
	}

	/**
	 * @return +OK code.
	 */
	public static String RsetPositive(){
	  return "+OK marked messages have been restored";
	}
	
	/**
	 * @return -ERR code. 
	 */
	public static String ErrorMessage(){
		  return "-ERR invalid command"; 
		}
	
	public static String PositiveServerReady(){
		  return "+OK POP3 server ready";
	}
}
