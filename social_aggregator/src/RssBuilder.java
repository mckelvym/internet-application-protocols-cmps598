/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import java.util.*;
import com.sun.syndication.feed.synd.*;
import com.sun.syndication.io.SyndFeedInput;
import com.sun.syndication.io.SyndFeedOutput;
import java.io.*;

/**
 *
 * @author troyji
 */
public class RssBuilder {
    
    @SuppressWarnings("empty-statement")
    public static void main(String[] args) throws Exception {
        RssBuilder builder = new RssBuilder("test.rss");
        
        builder.Load();
        
        ArrayList<Item> items = new ArrayList<Item>();
        
        for(int i = 0; i < 3; i++)
        {
            Item item = new Item();
            item.setContent("Some Content " + i);
            item.setFriendname("Friend " + i);
            item.setSource("Source " + i);
            item.setType("Type " + i);
            item.setTimestamp(new Date());
            items.add(item);
        }
        
        builder.SetItems(items);
        builder.Save();
        builder = null;
        
        
        
        builder = new RssBuilder("test.rss");
        builder.Load();
        builder.Save();
        List<Item> itemList = builder.GetItems();
        builder = null;
    }
    
    private String _filePath = "";
    private SyndFeed _feed = null;
    
    public RssBuilder(String filePath)
    {
        _filePath = filePath;
        
    }
    
    @SuppressWarnings("unchecked")
    public List<Item> GetItems()
    {
        List<Item> items = new ArrayList<Item>();
        
        for(Object i : _feed.getEntries())
        {
            try
            {
                SyndEntry rssItem =
                    (SyndEntry)i;

                Item item = new Item();
                item.setContent(rssItem.getDescription().getValue());
                item.setTimestamp(rssItem.getPublishedDate());

                List<SyndCategory> categories = (List<SyndCategory>)rssItem.getCategories();
                item.setSource(categories.get(0).getName());
                item.setType(categories.get(1).getName());
                item.setFriendname(categories.get(2).getName());

                items.add(item);
            }
            catch(Exception ex)
            {
                System.out.println("Error getting item from rss: " + ex.getMessage());
            }
        }
        
        return items;
    }
    
    public void SetItems(List<Item> items)
    {   
        ArrayList<SyndEntry> rssItems = new ArrayList<SyndEntry>();
        
        Random rand = new Random();
        
        for(Item i : items)
        {
            SyndEntry rssItem =
                new SyndEntryImpl();
            
            String title = i.getSource() + " (" + i.getType() + ") - " + i.getFriendname();
            rssItem.setTitle(title);
            
            //just give a random link to differentiate items
            rssItem.setLink("http://www.ull.edu/SocialAggregator/item_" + rand.nextInt());
            
            rssItem.setPublishedDate(i.getTimestamp());
            
            SyndContent desc = new SyndContentImpl();
            desc.setValue(i.getContent());
            rssItem.setDescription(desc);
            
            
            List<SyndCategory> categories = new ArrayList<SyndCategory>();
            SyndCategory source = new SyndCategoryImpl();
            source.setName(i.getSource());
            categories.add(source);
            SyndCategory type = new SyndCategoryImpl();
            type.setName(i.getType());
            categories.add(type);
            SyndCategory friend = new SyndCategoryImpl();
            friend.setName(i.getFriendname());
            categories.add(friend);
            rssItem.setCategories(categories);
            
            rssItems.add(rssItem);
        }
        
        _feed.setFeedType("rss_2.0");
        _feed.setTitle("Social Aggregation");
        _feed.setDescription("Social Network Aggregation");
        _feed.setLink("http://www.ull.edu/SocialAggregator");
        _feed.setEntries(rssItems);
    }
    
    public void Load()
    {
        if(new File(_filePath).exists())
        {
            try
            {
                FileReader reader = new FileReader(_filePath);
                SyndFeedInput input = new SyndFeedInput();
                _feed = input.build(reader);
            }
            catch(Exception ex)
            {
                System.out.println("Error loading RSS file: " + ex.getMessage());
                _feed = new SyndFeedImpl();
            }
        }
        else
        {
            _feed = new SyndFeedImpl();
        }
    }
    
    
    public void Save()
    {
        try
        {
            FileWriter writer = new FileWriter(_filePath);
            SyndFeedOutput output = new SyndFeedOutput();
            output.output(_feed, writer);
        }
        catch(Exception ex)
        {
            System.out.println("Error saving RSS file: " + ex.getMessage());
        }
    }
}
