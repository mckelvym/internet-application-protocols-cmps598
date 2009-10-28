package emailClient;

import java.io.*;
import java.net.*;
//import org.apache.log4j.*;

public class Connection {

    Socket catSocket = null;
    PrintStream os = null;
    BufferedReader is = null;
    String hostname = "";
    int sPort = 0;

    Connection(String address, int port) {
        hostname = address;
        sPort = port;
    }

    public boolean Connect() throws Exception {
        try { // create socket and input/output streams
            catSocket = new Socket(hostname, sPort);
            os = new PrintStream(catSocket.getOutputStream());
            is = new BufferedReader(new InputStreamReader(catSocket.getInputStream()));
        } catch (UnknownHostException e) {
            System.err.println("Don't know about host: " + hostname);
            throw new Exception("Don't know about host: " + hostname);
        } catch (IOException e) {
            System.err.println("Couldn't get I/O for the connection to: " + hostname);
            throw new Exception("Couldn't get I/O for the connection to: " + hostname);
        }
        return true;
    }

    public void Disconnect() {
        try {
            // clean up:
            os.close();
            is.close();
            catSocket.close();
        } catch (IOException e) {
            System.err.println("Couldn't close socket properly." + e.getMessage());
        }
    }

    public void Write(String str) {
        if (os != null) {
            os.println(str);
        }
    }

    public String Read() throws IOException {
        String str = null;
        if (is != null) {
            str = is.readLine();
        }
        return str;
    }
}
