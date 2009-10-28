import java.io.*;
import org.apache.log4j.*;

public class EmailDatabase implements IEmailDatabase{

static Logger log = Logger.getLogger(EmailDatabase.class);
protected EmailDatabase() {}
public static EmailDatabase instance = null;
public static EmailDatabase getInstance()  {
   if(instance ==null)
   {
      instance = new EmailDatabase();
   }
   return instance;
}

public synchronized void WriteMail(String userId,String mail,String mailId){
	log.debug("userId = " + userId + " mail content " + mail + "name of the mail" + mailId);
	File myDir = new File(userId);
	if (myDir.isDirectory()) {
		try
		{
			File mailFile = new File(userId,mailId);
	        BufferedWriter bufferedWriter = new BufferedWriter(new PrintWriter(mailFile));
	        bufferedWriter.write(mail);
	        bufferedWriter.close();
            notify();
		}
		catch(IOException e)
		{
			log.fatal("unable to write to file specified" + e);
		}
	}
	else{
		log.fatal("unable to write to file specified.");
        notify();
	}
}

public synchronized boolean  DeleteMail(String userId,String mailId)
{
     File mDir = new File(userId);
     while(mDir.isDirectory())
     {
         File delFile = new File(userId,mailId);
         log.debug("mail deleted");
	   notify();
         return delFile.delete();
     }
     log.debug("user not present");
     notify();
     return false;
}

public synchronized boolean UserExists(String userId) 
{
    File mDir = new File(userId);

    if(mDir.isDirectory() && !(userId.equals("src") || userId.equals("bin") || userId.equals("doc"))) 
    {
       log.debug("user exists");
	 notify();
       return true ;
    }
    else
    {           
	 notify();                                      
       return false ;
    }
}

public synchronized String RetrieveMail(String userId,String mailId)
{
    File mDir = new File(userId);
    while(mDir.isDirectory())
    {
       try
       {
         File retrieveFile = new File(userId,mailId);
         boolean exists = retrieveFile.exists();

         if(exists)
         {
            BufferedReader br = new BufferedReader(new FileReader(retrieveFile));
            String mail;
            String message = new String();
            while((mail = br.readLine())!=null)
            {
              message += mail +"\n";
              
            }
            return message;
         }
         else
         {
		notify();
            return "file does not exist";
         }
       }
       catch (IOException e)
       {
          log.error("unable to retrieve mail" + e);
       }
    }
    notify();
    return "user does not exist";
}

public synchronized String[] ListMail(String userId)
{
   File myDir = new File(userId);
   while(myDir.isDirectory())
   {                  
      String[] messageList = myDir.list();    
	notify();
      return messageList;
   }
 notify();
 return null;
 }

public synchronized String GetProperties(String userId,String mailId)
{
 File myDir = new File(userId);

                                           
    if(myDir.isDirectory())
    {
        File byteFile = new File(userId,mailId);
        boolean mailExists = byteFile.exists();
        if(mailExists)
        {
           
           long length = byteFile.length();
           String fileSize = Long.toString(length);
           notify(); 
           return fileSize;
        }
        else
        {
           log.fatal("mailId does not exist"); 
           notify();
        }
    }
    return null;  
}

public synchronized int GetNumMessages(String userId)
{
   File myDir = new File(userId);
   if(myDir.isDirectory())
   {
      int numOfFiles = myDir.listFiles().length;
	notify();
      return numOfFiles;
   }
   else
   {
      log.debug("user does not exist");
	notify();
      return 0;
   }
}

public  synchronized String BoxSize(String userId)
{
  String boxSize = "";
  int foldersize=0;
  File myDir = new File(userId);
  if(myDir.isDirectory())
  {
     File[] filelist = myDir.listFiles();
     for(int i = 0; i < filelist.length;i++)
     {
       foldersize+=filelist[i].length();
     }
     boxSize = Long.toString(foldersize);
     notify();
     return boxSize;   
  }
  else
  {
    log.debug("NO mailbox error");
    notify();
    return null;
  }    
   
}

public synchronized boolean MailExists(String userId,String mailId)
{
  File myDir = new File(userId);
  if(myDir.isDirectory())
  {
    File mail = new File(myDir,mailId);
    boolean exists = mail.exists();
    if(exists)
    {
      log.debug("mail exists");
	notify();
      return true;
    }
    else
    {
      notify();
      return false;
    }
  }
  else
  {
    log.debug("user does not exists");
    notify();
    return false;
  }
}
   
}
