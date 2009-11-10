

import java.util.Date;
import java.util.List;
import java.util.Vector;


import net.spy.digg.Digg;
import net.spy.digg.DiggException;
import net.spy.digg.Story;
import net.spy.digg.StoryParameters;
import net.spy.digg.User;

public class DiggWrapper implements ISourceWrapper{
	
	private Digg digg;
	final public String ID = "Digg";
	final public String STATUS = "digg";
	private String user;
	
	public DiggWrapper(String username, String password) {
	this.user = username;
	digg=new Digg("http://www.abc.com/");
	}

	@Override
	public List<Item> getAll() throws Exception {
		List<Item> messages = new Vector<Item>();
		try {
			for (Story story : digg.getStories(null)){
				messages.add(new Item(
										ID, 
										new Date(story.getSubmittedTimestamp()),
										story.getUser().getName(), 
										story.getDescription(), 
										STATUS));
			}
			
		} catch (DiggException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return messages;
	}

	@Override
	public List<Item> getAll(Date since) throws Exception {
		List<Item> messages = new Vector<Item>();
		StoryParameters p = new StoryParameters();
		
		if( since != null){
			p.setMinSubmitDate(since.getTime());
			for (Story story : digg.getStories(p)){			
			
				messages.add(new Item(
							    ID, 
							    new Date(story.getSubmittedTimestamp()), 
							    story.getUser().getName(), 
							    story.getDescription(), 
							    STATUS));
			}
		}
		return messages;
	}

	public List<Item> getAFriendsStories(String u) throws Exception{
		List<Item> messages = new Vector<Item>();
		StoryParameters p = new StoryParameters();
		
		for (Story story : digg.getFriendsSubmissions(u,p)){
			messages.add(new Item(
					ID, 
					new Date(story.getSubmittedTimestamp()),
					story.getUser().getName(), 
					story.getDescription(), 
					STATUS));

		}
		return messages;
	}
	
	public List<String> getFriends(String u) throws Exception{
	
		List<String> friends = new Vector<String>();
		for (User friend : digg.getFriends(u, null)){
			friends.add(friend.getName());
		}
		return friends;
	}
}
