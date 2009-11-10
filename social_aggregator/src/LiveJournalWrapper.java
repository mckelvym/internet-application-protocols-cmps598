import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.URL;
import java.net.UnknownHostException;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;
import java.util.Vector;
import com.sun.syndication.feed.synd.SyndEntryImpl;
import com.sun.syndication.feed.synd.SyndFeed;
import com.sun.syndication.io.FeedException;
import com.sun.syndication.io.SyndFeedInput;
import com.sun.syndication.io.XmlReader;

public class LiveJournalWrapper implements ISourceWrapper {

	final public String ID = "LiveJournal";
	final private String rssSuffix = ".livejournal.com/data/rss";
	private String username;
	private LJAuth auth;
	
	public LiveJournalWrapper(String username, String password) {
		this.username = username;
		this.auth = new LJAuth(password);
				
//		postString = "mode=getfriends&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=friendof&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=getevents&user=cmps598&selecttype=syncitems&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=getevents&user=cmps598&selecttype=syncitems&usejournal=creatrix&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=getfriendgroups&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=getusertags&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=login&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=sessiongenerate&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
//		
//		postString = "mode=syncitems&user=cmps598&" + auth.getAuthString();
//		printTable(postString(postString));
	}

	@Override
	public List<Item> getAll() throws Exception {
		List<Item> messages = new Vector<Item>();
		
		auth.getChallenge();
		for (String friend : getFriendsIDs()){
			addEntries(messages, friend, null);
		}
    
        return messages;
	}
	
		@Override
	public List<Item> getAll(Date since) throws Exception {
		List<Item> messages = new Vector<Item>();
		
		auth.getChallenge();
		for (String friend : getFriendsIDs()){
			addEntries(messages, friend, since);
		}
    
        return messages;
	}

	public List<String> getFriends() throws Exception{
//		System.out.print("Getting friend list..");
		List<String> friends = new Vector<String>();
		String postString = "mode=getfriends&user=" + username + "&" + auth.getAuthString();
		Hashtable<String, String> t = postString(postString);
		int numFriends;
		
		if (!success(t))
			throw new Exception("HTTP Post was not successful.");
		
		numFriends = Integer.parseInt(t.get("friend_count"));
		for (int i = 1; i <= numFriends; i++){
			friends.add(t.get("friend_" + Integer.toString(i) + "_user"));
		}
		
//		System.out.println("done.");
		return friends;
	}
	
	public List<String> getFriendsIDs() throws Exception{
//		System.out.print("Getting friend list..");
		List<String> friends = new Vector<String>();
		String postString = "mode=getfriends&user=" + username + "&" + auth.getAuthString();
		Hashtable<String, String> t = postString(postString);
		int numFriends;
		
		if (!success(t))
			throw new Exception("HTTP Post was not successful.");
		
		numFriends = Integer.parseInt(t.get("friend_count"));
		for (int i = 1; i <= numFriends; i++){
			friends.add(t.get("friend_" + Integer.toString(i) + "_user"));
		}
		
//		System.out.println("done.");
		return friends;
	}
	
	@SuppressWarnings("unchecked")
	private void addEntries(List<Item> messages, String username, Date since) throws IllegalArgumentException, FeedException, IOException{
//		System.out.println("URL: " + "http://" + username + rssSuffix);
		URL feedUrl = new URL("http://" + username + rssSuffix);

        SyndFeedInput input = new SyndFeedInput();
        SyndFeed feed = input.build(new XmlReader(feedUrl));

        for (SyndEntryImpl entry : (List<SyndEntryImpl>) feed.getEntries()){
        	if (since != null && entry.getPublishedDate().before(since))
				break;
        	
        	messages.add(new Item(
        			ID, 
        			entry.getPublishedDate(), 
        			username, 
        			entry.getTitle() + " :: " + entry.getDescription().getValue(), 
        			"Post"));
        }
	}
	
	/**
	 * Original code similar to jLiveJournal. Post a query to the live journal server.
	 * @param postString
	 * @return
	 * @throws IOException 
	 * @throws UnknownHostException 
	 */
	private static Hashtable<String, String> postString(String postString) throws UnknownHostException, IOException{
		java.net.Socket serverSocket;
		PrintWriter out;
		BufferedReader in;
		List<String> lines = new Vector<String>();
		Hashtable<String, String> returnPairs = new Hashtable<String, String>();
		
		serverSocket = new java.net.Socket("www.livejournal.com", 80);

		out = new PrintWriter( serverSocket.getOutputStream(), true /*autoFlush*/ );
		in = new BufferedReader( new InputStreamReader( serverSocket.getInputStream() ) );

		// send HTML header
		out.println("POST /interface/flat HTTP/1.1");
		out.println("Host: www.livejournal.com");
		out.println("Content-type: application/x-www-form-urlencoded");
		out.println("Content-length: " + postString.length());
		out.println("");
		out.println(postString);

		// check for success or failure
		boolean header = true;		// while this is true, we are in the header, so skip lines
		boolean more = true;
		while (more)
		{
			String line = in.readLine();
			if (line == null)					// end of message
				more = false;
			else if (header == false){
				lines.add(line);
			}	
			else if (line.equals(""))
				header = false;
		}
		
		for (int i = 0; i < lines.size(); i += 2){
			returnPairs.put(lines.get(i), lines.get(i+1));
		}
			
		return returnPairs;
	}
	
	/**
	 * Determine if HTTP query was successful or not.
	 * @param t
	 * @return
	 */
	public boolean success(Hashtable<String, String> t){
		if (!t.containsKey("success"))
			return false;
		if (!t.get("success").equals("OK"))
			return false;
		return true;
	}
	
	private class LJAuth{
		private String password;
		private String auth_string;
		private boolean gotChallenge;
		
		public LJAuth(String password){
			this.password = password;
			this.gotChallenge = false;
		}
		
		public void getChallenge() throws Exception{
			if (!gotChallenge){
//				System.out.print("Getting challenge...");
				String auth_method;
				String auth_challenge;
				String auth_response;
				String postString = "mode=getchallenge";
				Hashtable<String, String> t = postString(postString);
				
				if (!success(t))
					throw new Exception("HTTP Post was not successful.");
				
				auth_method = "challenge";
				auth_challenge = t.get("challenge");
				auth_response = Utils.MD5(auth_challenge + Utils.MD5(password));
				auth_string = "auth_method=" + auth_method 
					+ "&auth_challenge=" + auth_challenge
					+ "&auth_response=" + auth_response;
				gotChallenge = true;
//				System.out.println("done.");
			}
		}
		
		public String getAuthString(){
//			return "password=" + password;
			return auth_string;
		}
	}
}
