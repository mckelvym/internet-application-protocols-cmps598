import java.util.ArrayList;
import java.util.List;


public class Main {

	/**
	 * @param args
	 * @throws Exception 
	 */
	public static void main(String[] args) throws Exception {
		List<Item> lastFmItems = demoLastFM();
		List<Item> twitterItems = demoTwitter();
		List<Item> diggItems = demoDigg();
		List<Item> liveJournalItems = demoLiveJournal();
		List<Item> rssItems = demoRSS();
		
		               
                List<Item> allItems = new ArrayList<Item>();
                allItems.addAll(diggItems);
                allItems.addAll(lastFmItems);
                allItems.addAll(twitterItems);
                allItems.addAll(liveJournalItems);        
                allItems.addAll(rssItems);
                
                RssBuilder builder = new RssBuilder("test.rss");
                builder.Load();
                builder.SetItems(allItems);
                builder.Save();
                builder = null;
                
                builder = new RssBuilder("test.rss");
                builder.Load();
                List<Item> retItems = builder.GetItems();
                
		Main.printItems(retItems);
	}
	
	public static List<Item> demoTwitter() throws Exception{
		System.out.println("Getting Twitter info, please wait..");
		return new TwitterWrapper("cmps598", "REDACTED").getAll();
	}
	
	public static List<Item> demoLastFM() throws Exception{
		System.out.println("Getting LastFM info, please wait..");
		return new LastFMWrapper("honeybadger77").getAll();
	}
	
	public static List<Item> demoDigg() throws Exception{
		System.out.println("Getting Digg info, please wait..");
		return new DiggWrapper("cmps598", "REDACTED").getAll();
	}
	
	public static List<String> demoDiggFriends() throws Exception{
		System.out.println("Getting Digg info, please wait..");
		return new DiggWrapper("cmps598", "REDACTED").getFriends("cmps598");
	}
	
	public static List<Item> demoLiveJournal() throws Exception{
		System.out.println("Getting LiveJournal info, please wait..");
		return new LiveJournalWrapper("cmps598", "REDACTED").getAll();
	}
	
	public static List<Item> demoRSS() throws Exception{
		System.out.println("Getting RSS feed info, please wait..");
		return new RSSWrapper("http://apod.nasa.gov/apod.rss", "Astronomy Picture of the Day").getAll();
	}
	
	public static void printItems(List<Item> items){
		for (Item item : items){
			System.out.println("[" + item.getSource() + "->" + item.getType() + " (" + item.getTimestamp() + ")] " + item.getFriendname() + " :: " + item.getContent());
		}
	}
	
	public static void printStrings(String s, List<String> items){
			System.out.println(s + items.toString());
	}
}
