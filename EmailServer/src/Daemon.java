
import java.io.File;
import org.apache.log4j.Logger;

/**
 * Daemonizing class.
 * @author mark
 *
 */
public class Daemon {
	
	static Logger log = Logger.getLogger("Daemon");
	static protected boolean shutdownRequested = false;
	
	/**
	 * Detach from standard out and error once startup is complete.
	 */
	static public boolean daemonize(){
		log.debug("Attempting to find daemon pidfile.");
		String daemon_file = System.getProperty("daemon.pidfile");
		if (daemon_file == null){
			log.warn("Daemon pidfile couldn't be found.");
			return false;
		}
		log.debug("Daemon pidfile found.");
		new File(daemon_file).deleteOnExit();
		log.debug("Closing streams.");
		System.out.close();
		System.err.close();
		log.debug("Adding shutdown hook.");
		Runtime.getRuntime().addShutdownHook(
				new Thread() { 
					public void run(){
						Daemon.shutdown();
					}
				}
			);
		return true;
	}
	
	static public void shutdown(){
		log.info("Shutdown requested.");
		Daemon.shutdownRequested = true;
	}
	
	static public boolean isShutdownRequested(){
		return Daemon.shutdownRequested;
	}
}
