import java.io.*;
import java.net.*;
//import org.apache.log4j.*;

/**
 * Another shameless theft.
 */
public class SMTPRelayConnection {
	Socket catSocket = null;
	PrintStream os = null;
	BufferedReader is = null;
	String hostname = "";
	int sPort = 0;

	SMTPRelayConnection(String address, int port) {
		hostname = address;
		sPort = port;
	}

	public boolean connect() {
		try { // create socket and input/output streams
			catSocket = new Socket(hostname, sPort);
			os = new PrintStream(catSocket.getOutputStream());
			is = new BufferedReader(new InputStreamReader(catSocket.getInputStream()));
		} catch (UnknownHostException e) {
			System.err.println("Don't know about host: " + hostname);
         return false;
		} catch (IOException e) {
			System.err.println("Couldn't get I/O for the connection to: " + hostname);
         return false;
		}
      return true;
	}

	public void disconnect() {
		try {
			// clean up:
			os.close();
			is.close();
			catSocket.close();
		} catch (IOException e) {
			System.err.println("Couldn't close socket properly." + e.getMessage());
		}
	}

	public void write(String str) {
		if (os != null)
			os.println(str);
	}

	public String read() throws IOException {
		String str = null;
		if (is != null)
			str = is.readLine();
		return str;
	}
}
