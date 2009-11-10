import java.net.URL;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import com.sun.syndication.feed.synd.SyndEntryImpl;
import com.sun.syndication.feed.synd.SyndFeed;
import com.sun.syndication.io.SyndFeedInput;
import com.sun.syndication.io.XmlReader;

/**
 * @author mark
 *
 */
public class RSSWrapper implements ISourceWrapper {

	String ID;
	String feedLocation;
	
	/**
	 * 
	 */
	public RSSWrapper(String feedLocation, String feedName) {
		this.feedLocation = feedLocation;
		this.ID = feedName;
	}

	/* (non-Javadoc)
	 * @see ISourceWrapper#getAll()
	 */
	@Override
	public List<Item> getAll() throws Exception {
		return this.getAll(null);
	}

	/* (non-Javadoc)
	 * @see ISourceWrapper#getAll(java.util.Date)
	 */
	@SuppressWarnings("unchecked")
	@Override
	public List<Item> getAll(Date since) throws Exception {
		List<Item> messages = new Vector<Item>();
		URL feedUrl = new URL(feedLocation);

        SyndFeedInput input = new SyndFeedInput();
        SyndFeed feed = input.build(new XmlReader(feedUrl));

        for (SyndEntryImpl entry : (List<SyndEntryImpl>) feed.getEntries()){
        	if (since != null && entry.getPublishedDate().before(since))
				break;
        	
        	messages.add(new Item(
        			ID, 
        			entry.getPublishedDate(), 
        			entry.getTitle(), 
        			entry.getDescription().getValue(), 
        			"RSS"));
        }
        return messages;
	}
}
