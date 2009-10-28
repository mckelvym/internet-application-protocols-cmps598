
/**
 *
 * Interface to use for TCP communication implementations.
 * 
 * @author troyji
 */
public interface ITcp {
    
    /**
     * Used to send data to a connected client
     * 
     * @param data     A string of data received over the connection
     * @param clientId The client to send the data to
     * 
     */
    void Send(String data, String clientId);
    
    /**
     * Used to add TCP Listeners which will be informed of incoming data
     * 
     * @param tcpListener Listener to be informed of incoming data
     * 
     */
    void SetTcpListener(ITcpListener tcpListener);
    
    /**
     * Disconnects a client connection.
     * 
     * @param clientId The client to disconnect
     */
    void DisconnectClient(String clientId);
    

}
