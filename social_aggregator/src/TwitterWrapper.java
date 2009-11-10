import java.util.Date;
import java.util.List;
import java.util.Vector;
import twitter4j.*;

public class TwitterWrapper implements ISourceWrapper{

	final public String ID = "Twitter";
	final public String STATUS = "Tweet";
	final public String MESSAGE = "Direct Message";
	private Twitter twitter;
	
	public TwitterWrapper(String username, String password) {
		twitter = new Twitter(username, password);
	}

	/**
	 * Get all friends status and all messages.
	 */
	public List<Item> getAll() throws Exception {
		List<Item> messages = new Vector<Item>();
		try {
			for (Status status : twitter.getFriendsTimeline()){
				messages.add(new Item(
						ID, 
						status.getCreatedAt(), 
						status.getUser().getName(), 
						status.getText(), 
						STATUS));
			}
		} catch (TwitterException e) {
			throw new Exception("Couldn't get list of status updates: " + e.getMessage());
		}
		
		for (DirectMessage message : twitter.getDirectMessages()){
			messages.add(new Item(
					ID, 
					message.getCreatedAt(), 
					message.getSender().getName(), 
					message.getText(), 
					MESSAGE));
		}
		return messages;
	}
	
	public List<Item> getAllPublic(Date since) throws Exception {
		List<Item> messages = new Vector<Item>();
		
		try {
			for (Status status : twitter.getPublicTimeline(since.getTime())){
					messages.add(new Item(
							ID, 
							status.getCreatedAt(), 
							status.getUser().getName(), 
							status.getText(), 
							STATUS));
			}
		} catch (TwitterException e) {
			throw new Exception("Couldn't get list of status updates." + e.getMessage());
		}
		return messages;
	}
	
	/**
	 * Get all friends status and all messages.
	 */
	public List<Item> getAll(Date since) throws Exception {
		List<Item> messages = new Vector<Item>();
		int page = 1;
		boolean keepGoing = true;
		
		try {
			while (keepGoing){
				for (Status status : twitter.getFriendsTimeline(new Paging(page++))){
					System.out.println(status.getCreatedAt());
					System.out.println(since);
					if (status.getCreatedAt().before(since)){
						keepGoing = false;
						break;
					}
					messages.add(new Item(
							ID, 
							status.getCreatedAt(), 
							status.getUser().getName(), 
							status.getText(), 
							STATUS));
				}
			}
		} catch (TwitterException e) {
			throw new Exception("Couldn't get list of status updates." + e.getMessage());
		}
		
		keepGoing = true;
		page = 1;
		while (keepGoing){
			for (DirectMessage message : twitter.getDirectMessages(new Paging(page++))){
				if (message.getCreatedAt().before(since)){
					keepGoing = false;
					break;
				}
				messages.add(new Item(
						ID, 
						message.getCreatedAt(), 
						message.getSender().getName(), 
						message.getText(), 
						MESSAGE));
			}
		}
		return messages;
	}

	
	/**
	 * Send an update message. "Tweet"
	 * @param message The message to update with.
	 * @throws Exception
	 */
	public void update(String message) throws Exception{
		try {
			@SuppressWarnings("unused")
			Status status = twitter.updateStatus(message);
		} catch (TwitterException e) {
			throw new Exception("Couldn't update status: " + e.getMessage());
		}
	}
	
	/**
	 * Send a direct message to a user.
	 * @param username Username to send the message to.
	 * @param message The message to send.
	 * @throws Exception
	 */
	public void updateTo(String username, String message) throws Exception{
		try {
			twitter.sendDirectMessage(username, message);
		} catch (TwitterException e) {
			throw new Exception("Couldn't send message to " + username + ": " + e.getMessage());
		}
	}
	
	/**
	 * Add a new friendship, and "follow" (Twitter terminology).
	 * @param username User to add as a friend and follow.
	 * @throws Exception
	 */
	public void addFriend(String username) throws Exception{
		try {
			twitter.createFriendship(username, true);
		} catch (TwitterException e) {
			throw new Exception("Couldn't add friend " + username + ": " + e.getMessage());
		}
	}
	
	public List<String> getFriends() throws Exception{
		List<String> friends = new Vector<String>();
		try {
			for (User friend : twitter.getFriendsStatuses()){
				friends.add(friend.getName());
			}
		} catch (TwitterException e) {
			throw new Exception("Couldn't get friend list: " + e.getMessage());
		}
		return friends;
	}
}
