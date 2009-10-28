/**
 * Structure for an POP3Handler when using LIST without parameters
 * @author dallas
 */
public class MailPair {
	String mailIndex;
	String mailId;
	String mailSize;
	
	public MailPair(String _mailIndex, String _mailId, String _mailSize){
		this.mailIndex = _mailIndex;
		this.mailId   = _mailId;
		this.mailSize = _mailSize;
	}
}
