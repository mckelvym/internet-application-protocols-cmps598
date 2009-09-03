
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

import org.apache.log4j.Logger;

/**
 * @author mark
 * Create a new rcat server. The server will listen for connections on the
 * specified port and read a filename from a connected client. The server
 * will attempt to open the requested file and send the information back
 * to the client.
 */
public class RCatd {
	static final PrintStream cout = System.out;
	static Logger log = Logger.getLogger("RCatd");
	
	public static void main(String args[]){
		log.debug("Attempting to daemonize.");
		if (Daemon.daemonize()){
			if (args.length == 1)
				new RCatd(Integer.parseInt(args[0]));
			else
				new RCatd(1093);	
		}
		else log.warn("Couldn't daemonize.");
		
	}
	
	/**
	 * Create a new rcat server. The server will listen for connections on the
	 * specified port and read a filename from a connected client. The server
	 * will attempt to open the requested file and send the information back
	 * to the client.
	 * @param port The port to listen on.
	 */
	RCatd(int port){
		ServerSocket serverSocket = null;
		
		serverSocket = TCPSocket.bind(port);
		
		while(serverSocket != null){
			new TCPFileRequestHandler(TCPSocket.accept(serverSocket)).start();
				
			
		}
		TCPSocket.close(serverSocket);
	}
	
	public void handle_request(){
		
	}
}
