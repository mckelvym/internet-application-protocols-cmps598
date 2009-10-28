/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * Interface used for email protocols used in the email server.
 * 
 * @author troyji
 */
public interface IEmailProtocol {

    /**
     * Used to get a port number for the tcp communications for this protocol.
     * @return port number to use for the tcp object provided by Initialize
     */
    int GetPort();
    
    /**
     * Used to initialize the protocol.
     * 
     * @param tcp Instantiated tcp object used to communicate with clients
     * @param db Instantiated database object used to store and retrieve mail
     * 
     */
    void Initialize(ITcp tcp, IEmailDatabase db);
    
    /**
     * Used to inform the protocol that it the server is about to shut down
     */
    void Stop();
}
