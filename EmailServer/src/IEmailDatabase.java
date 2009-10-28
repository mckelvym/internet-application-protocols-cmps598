
/**
 *
 * Interface to use for mail storage and retrieval implementations.
 * 
 * @author troyji
 */
public interface IEmailDatabase  {

	/**
	 * Used to save a mail for the given user and contents. 
	 * @param userId The name of the mail recipient.
	 * @param mailId The unique mail id.
	 * @param mail Entire mail content to be stored
	 */
    void WriteMail(String userId, String mailId, String mail);
    
    /**
     * Get a listing of all mails for the specified user. 
     * @param userId The name of the user to list mail for.
     * @return Hash table of mailid/mail content pairs for each mail 
     *         belonging to the user.
     */
    String[] ListMail(String userId);
    
    /**
     * Checks to see if a user is valid.
     * @param userId The name of the user to check.
     * @return True if the user exists.
     */
     boolean UserExists(String userId);
    
    /**
     * Delete the mail for the specified user from the filesystem. 
     * @param userId The name of the user.
     * @param mailId Unique mail id for the mail to delete.
     * @return True if everything went ok
     */
    boolean DeleteMail(String userId, String mailId);

    /**
     * Retrieve the contents of the specified mail.
     * @param userId The name of the user.
     * @param mailId Unique mail id for the mail to delete.
     * @return The contents of the specified mail.
     */
    String RetrieveMail(String userId, String mailId);
        
    /**
     * Get properties for a specified email.
     * @param userId The name of the user
     * @param mailId Unique mail id for the mail to delete
     * @return Hash table of key/value pairs of properties for the mail
     * 
     */
    String GetProperties(String userId, String mailId);

    /* return the number of messages in the mailbox*/
    /* @param userId */
     
    public int GetNumMessages(String userId);
    
    /* returns the mailbox size */
    /* @param userId */

    public String BoxSize(String userId);
   
    /* checks if the mail exists in the mailbox */
    /* returns true,if the mail exists */

    boolean MailExists(String userId,String mailid);
    
  
    
}
