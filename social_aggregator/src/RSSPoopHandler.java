
import java.io.*;
import java.util.*;

/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Noble Willis
 */
public class RSSPoopHandler implements Runnable{

    RSSPoopHandler(){
        init();
    }

    RSSPoopHandler(String POOPfilename){
        this();
        poopFile = POOPfilename;
    }

    private void init(){
        source="";
        param1="";
        param2="";
        splitStr = ":";
        allItems = new ArrayList<Item>();
    }

    /**
     * Check if a set of lines is valid.
     * @param source
     * @param param1
     * @param param2
     * @return
     */
    private boolean valid(String source, String param1, String param2){
    	if (source.toLowerCase().equals("source") &&
    			(param1.toLowerCase().startsWith("user") || 
    					param1.toLowerCase().equals("feed")) &&
    			(param2.toLowerCase().startsWith("pass") || 
    	    			param2.toLowerCase().equals("name")))
    		return true;
    	return false;			
    }
    
    /**
     * Concatenates the values in str together with split in the middle. For example,
     * a line "a:b:c" might be split by ":", then this method is called with split=":",
     * so the string returned would be "b:c"
     * @param str
     * @param glue The glue string between pieces
     * @return
     */
    private String peelFirst(String[] str, String glue){
    	String string = "";
    	for (int i = 1; i < str.length; i++){
    			if (i != 1)
    				string += glue;
    			string += str[i];
    	}
    	return string;
    }    
    
    private void poopParse(){
        try{
            FileInputStream fstream = new FileInputStream(poopFile+".poop");
            DataInputStream in = new DataInputStream(fstream);
            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            br.readLine();
            br.readLine();
            
            String strLine;

            while((strLine=br.readLine())!=null){
            	if (strLine.isEmpty())
            		continue;
            	
            	String sourceTokens[];
            	String param1Tokens[];
            	String param2Tokens[];
            	
            	sourceTokens = strLine.split(splitStr);
            	param1Tokens = br.readLine().split(splitStr);
            	param2Tokens = br.readLine().split(splitStr);
            	
            	if (valid(sourceTokens[0], param1Tokens[0], param2Tokens[0])){
            		source = this.peelFirst(sourceTokens, splitStr);
            		param1 = this.peelFirst(param1Tokens, splitStr);
            		param2 = this.peelFirst(param2Tokens, splitStr);
            		System.out.println("Getting info from " + source);
    	            if(source.equals("facebook")){
                        allItems.addAll(new FacebookWrapper(param2).getAll());
                    }else if(source.equals("twitter")){
                        allItems.addAll(new TwitterWrapper(param1, param2).getAll());
                    }else if(source.equals("lastfm")){
                        allItems.addAll(new LastFMWrapper(param1).getAll());
                    }else if(source.equals("digg")){
                        allItems.addAll(new DiggWrapper(param1, param2).getAll());
                    }else if(source.equals("rss")){
                    	allItems.addAll(new RSSWrapper(param1, param2).getAll());
                    }else{
                        throw new UnsupportedOperationException(source+" not supported yet.");

                    }
            	}
            }
            in.close();
        }catch(Exception e){
        	e.printStackTrace();
        }
        System.out.println("Done.");
    }

    public void run() {

        poopParse();

        RssBuilder builder = new RssBuilder(poopFile + ".rss");
        builder.Load();
        builder.SetItems(allItems);
        builder.Save();
        builder = null;
        
    }

    private static String poopFile;
    private String source;
    private String param1;
    private String param2;
    private String splitStr;
    private List<Item> allItems;
}

