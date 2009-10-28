import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class SMTPMessage {
	/**
	 * Is this message from a saved file?
	 */
	String fileName;
	/**
	 * Also known as "TO:"
	 */
	protected String forwardPath;
	/**
	 * Also known as "FROM:"
	 */
	protected String reversePath;
	/**
	 * Mail contents.
	 */
	protected String messageBuffer;
	
	public SMTPMessage(String forwardPath, String reversePath, String messageBuffer) {
		this.setForwardPath(forwardPath);
		this.setReversePath(reversePath);
		this.setMessageBuffer(messageBuffer);
		this.fileName = new String();
	}
	
	public SMTPMessage(String forwardPath, String reversePath, String messageBuffer, String fileName) {
		this.setForwardPath(forwardPath);
		this.setReversePath(reversePath);
		this.setMessageBuffer(messageBuffer);
		this.fileName = fileName;
	}
	
	/**
	 * @return the forwardPath
	 */
	public String getForwardPath() {
		return forwardPath;
	}
	
	/**
	 * Get domain of forward path.
	 * @return
	 * @throws Exception 
	 */
	public String getForwardDomain() throws Exception{
		String tokens[] = this.forwardPath.split("@");
		if (tokens.length > 1)
			return this.forwardPath.split("@")[1];
		else throw new Exception("Forward path formatted incorrectly");
	}
	
	/**
	 * @param forwardPath the forwardPath to set
	 */
	public void setForwardPath(String forwardPath) {
		this.forwardPath = forwardPath;
	}
	/**
	 * @return the reversePath
	 */
	public String getReversePath() {
		return reversePath;
	}
	/**
	 * @param reversePath the reversePath to set
	 */
	public void setReversePath(String reversePath) {
		this.reversePath = reversePath;
	}
	/**
	 * @return the messageBuffer
	 */
	public String getMessageBuffer() {
		return messageBuffer;
	}
	/**
	 * @param messageBuffer the messageBuffer to set
	 */
	public void setMessageBuffer(String messageBuffer) {
		this.messageBuffer = messageBuffer;
	}
	
	public void save(String fileName) throws IOException{
		BufferedWriter out = new BufferedWriter(new FileWriter(fileName));
		out.write(this.reversePath + "\n");
		out.write(this.forwardPath + "\n");
		out.write(this.messageBuffer);
		out.close();		
	}
	
	public static SMTPMessage open(String fileName) throws IOException{
		BufferedReader in = new BufferedReader(new FileReader(fileName));
		String reversePath = in.readLine();
		String forwardPath = in.readLine();
		String messageBuffer = new String();
		String line;
		while ((line = in.readLine()) != null){
			messageBuffer += line + "\r\n";
		}
		in.close();
		return new SMTPMessage(forwardPath, reversePath, messageBuffer, fileName);
	}
	
	public void deleteFromQueue(){
		if (fileName.length() > 0){
			new File(fileName).delete();
		}
	}
	
	/**
	 * @return the fromFile
	 */
	public boolean isFromFile() {
		return fileName.length() != 0;
	}

	/**
	 * @param fromFile the fromFile to set
	 */
	public void setFromFile(String fileName) {
		this.fileName = fileName;
	}
}
