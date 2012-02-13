import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * @author mark Create a new rcat server. The server will listen for connections
 *         on the specified port and read a filename from a connected client.
 *         The server will attempt to open the requested file and send the
 *         information back to the client.
 */
public class RCatd
{
	static final PrintStream	cout	= System.out;

	public static void main(final String args[])
	{
		if (args.length == 1)
		{
			new RCatd(Integer.parseInt(args[0]));
		}
		else
		{
			new RCatd(1093);
		}
	}

	/**
	 * Create a new rcat server. The server will listen for connections on the
	 * specified port and read a filename from a connected client. The server
	 * will attempt to open the requested file and send the information back to
	 * the client.
	 * 
	 * @param port
	 *            The port to listen on.
	 */
	RCatd(final int port)
	{
		ServerSocket serverSocket = null;
		Socket clientSocket = null;
		BufferedReader input = null;
		PrintStream output = null;
		String filename = null;

		serverSocket = TCPSocket.bind(port);

		while (serverSocket != null)
		{
			File file = null;
			clientSocket = TCPSocket.accept(serverSocket);
			input = TCPSocket.getInputStream(clientSocket);
			output = TCPSocket.getOutputStream(clientSocket);

			// read requested filename from client.
			if (input != null)
			{
				try
				{
					filename = input.readLine();
					cout.println("Filename requested: " + filename);
				}
				catch (final IOException e)
				{
					cout.println("Error: could not get filename from client.");
				}
			}

			// attempt to locate and read file, write back to client.
			if (filename != null && (file = new File(filename)).exists())
			{
				BufferedReader infile = null;
				try
				{
					infile = new BufferedReader(new FileReader(file));
					String readLine;

					output.println("MEOW OK"); // file was found
					try
					{
						// read lines from file, write to client
						while ((readLine = infile.readLine()) != null)
						{
							output.println(readLine);
						}
						infile.close();
					}
					catch (final IOException e)
					{
						cout.println("Error: could not read line from file.");
					}
				}
				catch (final FileNotFoundException e1)
				{
					cout.println("Error: could not open file for reading because it was not found.");
				}
			}
			else
			{
				cout.println("Error: filename not supplied or file does not exist.");
			}
			output.println("MEOW MEOW"); // done with file or file not found
			cout.println("Closing streams and connection.");
			TCPSocket.close(output);
			TCPSocket.close(input);
			TCPSocket.close(clientSocket);
		}
		TCPSocket.close(serverSocket);
	}
}
