import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintStream;
import java.net.Socket;

import org.apache.log4j.Logger;

/**
 * 
 */

/**
 * @author mark
 * 
 */
public class TCPFileRequestHandler extends Thread
{
	static Logger	log				= Logger.getLogger("TCPFileRequestHandler");
	Socket			clientSocket	= null;
	BufferedReader	input			= null;
	PrintStream		output			= null;
	String			filename		= null;

	/**
	 * 
	 */
	public TCPFileRequestHandler(final Socket clientSocket)
	{
		this.clientSocket = clientSocket;
	}

	/*
	 * (non-Javadoc)
	 * @see java.lang.Runnable#run()
	 */
	@Override
	public void run()
	{
		File file = null;
		input = TCPSocket.getInputStream(clientSocket);
		output = TCPSocket.getOutputStream(clientSocket);
		// read requested filename from client.
		if (input != null)
		{
			try
			{
				filename = input.readLine();
				log.info("Filename requested: '" + filename + "'");
			}
			catch (final IOException e)
			{
				log.warn("Could not get filename from client.");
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
						try
						{
							Thread.sleep(1000);
						}
						catch (final InterruptedException e)
						{
							log.error("Couldn't get enough sleep :(");
						}
					}
					infile.close();
				}
				catch (final IOException e)
				{
					log.warn("Could not read line from file.");
				}
			}
			catch (final FileNotFoundException e1)
			{
				log.warn("Could not open file for reading because it was not found.");
			}
		}
		else
		{
			log.warn("Filename not supplied or file does not exist.");
		}
		output.println("MEOW MEOW"); // done with file or file not found
		log.debug("Closing streams and connection.");
		TCPSocket.close(output);
		TCPSocket.close(input);
		TCPSocket.close(clientSocket);
	}

}
