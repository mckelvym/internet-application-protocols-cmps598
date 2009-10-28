/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
import java.net.*;
import java.io.*;


/**
     * This class implements the communications with each connected client.
 *
 * @author troyji
 */
public class TcpClientHandler implements Runnable{
    
    
    Socket _sock;
    BufferedReader _inStream;
    PrintWriter _outStream;

    boolean _isStarted = false;
    boolean _isKilled = false;
    String _clientID;
    ITcpListener _listener;

    public TcpClientHandler(String clientID, Socket clientSocket, ITcpListener listener) throws Exception
    {
        _sock = clientSocket;

        _clientID = clientID;
        _listener = listener;

    }

    public boolean IsStarted()
    {
        return _isStarted;
    }

    public boolean IsKilled()
    {
        return _isKilled;
    }

    public void Start() throws Exception
    {
        try   
        {
            _inStream = new BufferedReader(
                new InputStreamReader(
                    _sock.getInputStream()));
            _outStream = new PrintWriter(_sock.getOutputStream(), true);
            
            new Thread(this).start();
            _isStarted = true;
        }
        catch(Exception ex)
        {
            System.out.println("Error (ClientHandler Start): " + ex.getMessage());
        }

    }

    public void Kill()
    {
        try {
            _sock.close();
        } catch (Exception ex) {
        }

        _isStarted = false;
        _isKilled = true;
    }
    
    public void Send(String data)
    {
        _outStream.println(data);
    }

    public void run()
    {
        try {

            while(!_isKilled)
            {
                String line = _inStream.readLine();
                if(line != null)
                    _listener.DataReceived(_clientID, line);
            }

        } catch (Exception ex) {
            System.out.println("Error (ClientHandler run): " + ex.getMessage());
            this.Kill();
        }
    }
    
}
