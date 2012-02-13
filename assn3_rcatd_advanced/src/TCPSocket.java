import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;

import org.apache.log4j.Logger;

/**
 * @author mark TCP socket utilities.
 */
public class TCPSocket
{
	static final PrintStream	cout	= System.out;
	static Logger				log		= Logger.getLogger("TCPSocket");

	/**
	 * Accept an incoming connection. This is a blocking method.
	 * 
	 * @param serverSocket
	 *            A server socket that has already been bound.
	 * @return A new socket for the connected client or null.
	 */
	public static Socket accept(final ServerSocket serverSocket)
	{
		if (serverSocket != null)
		{
			try
			{
				return serverSocket.accept();
			}
			catch (final IOException e)
			{
				log.error("Couldn't accept incoming connection.");
			}
		}
		log.warn("Server socket is null.");
		return null;
	}

	/**
	 * Create a new socket and bind to given port.
	 * 
	 * @param port
	 *            Port to bind to, must be superuser to bind to <= 1023
	 * @return New socket server bound to specified port or null.
	 */
	public static ServerSocket bind(final int port)
	{
		try
		{
			return new ServerSocket(port);
		}
		catch (final IOException e)
		{
			log.error("Port " + port + " could not be opened for listening.");
		}
		log.warn("Couldn't bind to socket.");
		return null;
	}

	/**
	 * Create a new socket and bind to given port, connect to host.
	 * 
	 * @param host
	 *            The host to create a connection with.
	 * @param port
	 *            The port to use on host.
	 * @return New socket bound to specified host and port or null.
	 */
	public static Socket bind(final String host, final int port)
	{
		try
		{
			return new Socket(host, port);
		}
		catch (final UnknownHostException e)
		{
			log.error("Host '" + host + "' could not be found.");
		}
		catch (final IOException e)
		{
			log.error("Port " + port + " could not be opened for connection.");
		}
		log.warn("Couldn't bind to socket.");
		return null;
	}

	/**
	 * Close input stream if it is open.
	 * 
	 * @param b
	 *            The input stream to close.
	 */
	public static void close(final BufferedReader b)
	{
		if (b != null)
		{
			try
			{
				b.close();
			}
			catch (final IOException e)
			{
				log.error("Couldn't close reader properly.");
			}
		}
		else
		{
			log.warn("Buffered reader is null.");
		}
	}

	/**
	 * Close output stream if it is open.
	 * 
	 * @param p
	 *            The output stream to close.
	 */
	public static void close(final PrintStream p)
	{
		if (p != null)
		{
			p.close();
		}
		else
		{
			log.warn("Print stream is null.");
		}
	}

	/**
	 * Close server socket if it is open.
	 * 
	 * @param s
	 *            The server socket to close.
	 */
	public static void close(final ServerSocket s)
	{
		if (s != null)
		{
			try
			{
				s.close();
			}
			catch (final IOException e)
			{
				log.error("Couldn't close server socket properly.");
			}
		}
		else
		{
			log.warn("Server socket is null.");
		}
	}

	/**
	 * Close socket connection if it is open.
	 * 
	 * @param s
	 *            The socket to close.
	 */
	public static void close(final Socket s)
	{
		if (s != null)
		{
			try
			{
				s.close();
			}
			catch (final IOException e)
			{
				log.error("Couldn't close socket properly.");
			}
		}
		else
		{
			log.warn("Socket is null.");
		}
	}

	/**
	 * Get an input stream from a socket.
	 * 
	 * @param socket
	 *            Socket to get input stream from.
	 * @return The input stream from the socket or null.
	 */
	public static BufferedReader getInputStream(final Socket socket)
	{
		if (socket != null)
		{
			try
			{
				return new BufferedReader(new InputStreamReader(
						socket.getInputStream()));
			}
			catch (final IOException e)
			{
				log.error("Couldn't attach to input stream.");
			}
		}
		log.warn("Socket is null.");
		return null;
	}

	/**
	 * Get an output stream from a socket.
	 * 
	 * @param socket
	 *            Socket to get output stream from.
	 * @return The output stream from the socket or null.
	 */
	public static PrintStream getOutputStream(final Socket socket)
	{
		if (socket != null)
		{
			try
			{
				return new PrintStream(socket.getOutputStream());
			}
			catch (final IOException e)
			{
				log.error("Couldn't attach to output stream.");
			}
		}
		log.warn("Socket is null.");
		return null;
	}
}
