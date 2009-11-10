
import java.io.*;

/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Noble Willis
 */
public class RSSEngine implements Runnable{

    RSSEngine(){
        init();
    }

    RSSEngine(String POOPfilename){
        this();
    }

    private void init(){
        
    }

    private static String[] getActiveUsers(){
        String[] users = new String[0];

        try{
            FileInputStream fstream = new FileInputStream("active.users");
            DataInputStream in = new DataInputStream(fstream);
            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            users = new String[Integer.parseInt(br.readLine())];
            String strLine;
            int i;
            for(i=0;i<users.length;i++){
                if((strLine = br.readLine())==null)
                    break;
                System.out.println (strLine);
                users[i]=strLine;
                i++;
            }

            for(i=0;i<users.length;i++)
                System.out.println(users[i]);

            in.close();
        }catch(Exception e){
        	e.printStackTrace();
        }


        return users;
    }

    public static void main(String[] args){

	/*try {
            daemonize();
        }catch (Throwable e){
            logger.error("Startup failed.");
            e.printStackTrace();
	 }*/
          String[] filenames;
          File f = new File(".");
          filenames = f.list();

          FilenameFilter filter = new FilenameFilter() {
            public boolean accept(File dir, String name) {
                return name.endsWith("poop");
            }
          };

        filenames= f.list(filter);
        for(int i=0; i< filenames.length; i++)
            System.out.println(filenames[i]);

        System.out.println();
        String [] users = getActiveUsers();
        System.out.println(users.length);

        for(int i=0; i<users.length; i++)
            new Thread(new RSSPoopHandler(users[i])).start();
        

/*        String POOPfilename;
        Thread serv;
        if(args.length > 0){
           POOPfilename = args[0];
            serv = new Thread(new RSSEngine(POOPfilename));
        }else{
            serv = new Thread(new RSSEngine());
        }
        serv.start();
*/    }

    public void run() {

        
    }

}

/*  static public File getPidFile ()
    {
	return new File(System.getProperty("daemon.pidfile"));
    }

    static private Thread getMainDaemonThread()
    {
	return mainThread;
    }

    static protected void addDaemonShutdownHook()
    {
	Runtime.getRuntime().addShutdownHook( new Thread() {public void run() { rcatd.shutdown(); }});
    }

    static public boolean isShutdownRequested()
    {
	return shutdownRequested;
    }

    static public void shutdown()
    {
	shutdownRequested = true;

   try
       {
	   getMainDaemonThread().join();
       }
   catch(InterruptedException e)
       {
	   logger.error("Interrupted which waiting on main daemon thread to complete.");
       }
    }


    static public void daemonize()
    {
	mainThread = Thread.currentThread();

	getPidFile().deleteOnExit();
	System.out.close();
	System.err.close();
    }

    public static void main(String[] args) throws IOException {

	try {
            daemonize();
        }catch (Throwable e){
            logger.error("Startup failed.");
            e.printStackTrace();
	 }

    static private Thread mainThread;
    static protected boolean shutdownRequested = false;
 */
