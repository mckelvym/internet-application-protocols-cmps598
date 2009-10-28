
import java.net.*;
import java.util.*;

import org.apache.log4j.Logger;

/**
 * TCP socket utilities class.
 * @author mark
 */
public class TcpManager implements ITcp, Runnable, ITcpListener {
	static Logger log = Logger.getLogger("TcpManager");
	
    ServerSocket _server;
    
    Thread _serverThread;
    Hashtable<String, TcpClientHandler> _clientHandlers = 
            new Hashtable<String, TcpClientHandler>();
    Integer _clientCount = new Integer(0);
    boolean _isStarted = false;
    int _port;
    static boolean _isRunning = true;
    
    ITcpListener _listener = null;


    public TcpManager(int port)
    {
    	log.debug("TCP Manager instantiated for port: " + port);
        _port = port;
    }
        
            
    /**
     * Start the server (begin listening for connections).
     */
    public void Start()
    {
    	log.debug("Manager starting on port " + _port);
        _serverThread = new Thread(this);
        _isStarted = true;
        _serverThread.start();        
    }
   
    
    /**
     * Stops the server (stops listening for connections and disconnects
     * existing connections.
     */
    public void Stop()
    {
        //fire an exception in the server thread to force it to shut down
        try {
            _server.close();
        } catch (Exception ex) {
        }
        
        //stop client handlers
        Enumeration<String> keyEnumerator = _clientHandlers.keys();
        while(keyEnumerator.hasMoreElements())
        {
            _clientHandlers.get(keyEnumerator.nextElement()).Kill();
        }
        
        _isStarted = false;
    }
        
        
        
    public void Send(String data, String clientId) {
        log.debug("Sending data to client " + clientId + " on port " + _port);
        _clientHandlers.get(clientId).Send(data);
        
    }

    public void SetTcpListener(ITcpListener tcpListener) {
        log.debug("Registered listener on port " + _port);
        _listener = tcpListener;
        
    }

    public void DisconnectClient(String clientId) {
        log.debug("Disconnecting client " + clientId + " from port " + _port);
        try
        {
            _clientHandlers.get(clientId).Kill();
        }
        catch(Exception ex) { }
        
    }

    
    public void run() {
    	log.debug("Creating new server socket on port " + _port);
        try {
            
            _server = new ServerSocket(_port);
            
            //loop forever accepting new clients
            log.debug("Entering while loop for manager on port " + _port);
            while (_isStarted) {
                    
                try {
                	log.debug("Waiting for connection on port " + _port);
                    Socket clientSocket = _server.accept();
                    log.debug("Got connection on port " + _port);
                    _clientCount++;
                    String clientId = _clientCount.toString();
                                        
                    TcpClientHandler handler = new TcpClientHandler(clientId, clientSocket, this);
                    
                    log.debug("Starting handler.");
                    _clientHandlers.put(clientId, handler);
                    handler.Start();
                    
                    if(_listener != null) _listener.ClientConnected(clientId);
                    
               } catch (Exception ex) {
                    System.out.println("Error (TcpManager.run() while): " + ex.getMessage());
               }
           }

            
            
        } catch (Exception ex) {
            System.out.println("Error (TcpManager.run()): " + ex.getMessage());
        }
    }

    public void DataReceived(String clientId, String data) {
        if(_listener != null) _listener.DataReceived(clientId, data);
    }

    public void ClientConnected(String clientId) {
        if(_listener != null) _listener.ClientConnected(clientId);
    }
}
