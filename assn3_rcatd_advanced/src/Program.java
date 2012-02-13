import org.apache.log4j.Logger;

public class Program
{
	static protected boolean	shutdownRequested	= false;
	static Logger				log					= Logger.getLogger("Program");

	static public boolean isShutdownRequested()
	{
		return Program.shutdownRequested;
	}

	static public void shutdown()
	{
		log.info("Shutdown requested.");
		Program.shutdownRequested = true;
	}
}
