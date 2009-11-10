import java.util.*;
import net.roarsoftware.lastfm.*;

public class LastFMWrapper implements ISourceWrapper {

	final public String ID = "LastFM";
	private String apiKey = "REDACTED"; // need API for accessing resources
	private String userAgent; // identify your app
	private String user; // user to query against
	
	public LastFMWrapper(String user) {
		this.user = user;
		userAgent = "tst";
		Caller.getInstance().setUserAgent(userAgent);
//		Caller.getInstance().setDebugMode(true);
	}

	public List<Item> getAll() throws Exception {
		List<Item> list = new Vector<Item>();
		list.addAll(buildTrackList(User.getRecentTracks(user, apiKey), null, user, "Recent track"));
		for (User friend : User.getFriends(user, apiKey)){
			list.addAll(buildTrackList(User.getRecentTracks(friend.getName(), apiKey), null, friend.getName(), "Recent track"));
		}
		
		return list;
	}

	public List<Item> getAll(Date since) throws Exception {
		List<Item> list = new Vector<Item>();
		list.addAll(buildTrackList(User.getRecentTracks(user, apiKey), null, user, "Recent track"));
		for (User friend : User.getFriends(user, apiKey)){
			list.addAll(buildTrackList(User.getRecentTracks(friend.getName(), apiKey), null, friend.getName(), "Recent track"));
		}
		
		return list;
	}

	public List<String> getFriends() throws Exception {
		List<String> friends = new Vector<String>();
		for (User friend : User.getFriends(user, apiKey)){
			friends.add(friend.getName());
		}
		return friends;
	}
	
	private List<Item> buildTrackList(Collection<Track> tracks, Date since, String forUser, String type){
		List<Item> list = new Vector<Item>();
		for (Track track : tracks){
			if (since != null && track.getPlayedWhen().before(since))
				break;
			String content = track.getArtist() + " - " 
				+ track.getAlbum() + " - " 
				+ track.getName();
			list.add(new Item(ID, track.getPlayedWhen(), forUser, content, type));
		}
		return list;
	}
}
