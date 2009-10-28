

/**
 *
 * Interface to be used by tcp listner implementations which will listen for
 * data on an instance of ITcp.
 * 
 * @author troyji
 */
public interface ITcpListener {

    /**
     * Used to inform the listener of a string of incoming data
     * 
     * @param clientId The client who sent the data
     * @param data The string of data received from the client
     * 
     */
    void DataReceived(String clientId, String data);
      
    
    /**
     * Callback called when a client connects
     * 
     * @param clientId The client who sent the data
     * 
     */
    void ClientConnected(String clientId);
}
