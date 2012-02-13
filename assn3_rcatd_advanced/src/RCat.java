import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;

/**
 * @author mark Create a new rcat client. The client will attempt to connect to
 *         the ractd server on the specified port and request the specified
 *         filename be read and sent back.
 */
public class RCat
{
	static final PrintStream	cout	= System.out;

	public static void main(final String args[])
	{
		if (args.length != 3)
		{
			cout.println("Remotely cat a file with 'rcatd'.");
			cout.println("Usage: rcat <host> <port> <filename>");
		}
		else
		{
			new RCat(args[0], Integer.parseInt(args[1]), args[2]);
		}
	}

	/**
	 * Create a new rcat client. The client will attempt to connect to the ractd
	 * server on the specified port and request the specified filename be read
	 * and sent back.
	 * 
	 * @param host
	 *            Hostname to connect to, running ractd.
	 * @param port
	 *            Port that ractd is listening on.
	 * @param filename
	 *            Filename of requested remote file.
	 */
	RCat(final String host, final int port, final String filename)
	{
		Socket socket = null;
		BufferedReader input = null;
		PrintStream output = null;
		String readLine = null;

		socket = TCPSocket.bind(host, port);
		input = TCPSocket.getInputStream(socket);
		output = TCPSocket.getOutputStream(socket);

		// make sure streams are ok..
		if (output != null && input != null)
		{
			output.println(filename);
			try
			{
				// get response from server
				readLine = input.readLine();
				// file was found
				if (readLine.equalsIgnoreCase("meow ok"))
				{
					// filter out response from server and just print remote
					// file contents
					while ((readLine = input.readLine()) != null)
					{
						if (!readLine.equalsIgnoreCase("meow meow"))
						{
							cout.println(readLine);
						}
					}
				}
				// file was not found
				else if (readLine.equalsIgnoreCase("meow meow"))
				{
					cout.println("Error: file not found.");
				}
				else
				{
					cout.println("Error: unsupported protocol. Line reads: "
							+ readLine);
				}
			}
			catch (final IOException e)
			{
				cout.println("Error: could not get response from server.");
			}
		}
		else if (socket != null)
		{
			cout.println("Error: could not establish two-way communication with server.");
		}

		TCPSocket.close(output);
		TCPSocket.close(input);
		TCPSocket.close(socket);
	}
}
