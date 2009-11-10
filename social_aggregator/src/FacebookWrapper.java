

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.URL;
import java.net.URLEncoder;
import java.util.*;

public class FacebookWrapper implements ISourceWrapper
{
    private String sessionKey;
    static String api_key = "REDACTED";
    static String secret = "REDACTED";
    static String url = "http://api.facebook.com/restserver.php";
		           	
    public FacebookWrapper(String sessionKey)
    {
        this.sessionKey = sessionKey;
    }
	   
    public String  StreamGet()
    {
        //gets the user wall
        String answer = "";
        String[] paramNames = new String[5];
        String[] paramVals = new String[5];
        paramNames[0] = "api_key";
        paramNames[1] = "method";
        paramNames[2] = "session_key";
        paramNames[3] = "sig";
        paramNames[4] = "v";
        paramVals[0] = api_key;
        paramVals[1] = "Stream.get";
        paramVals[2] = sessionKey;
        paramVals[4] = "1.0";
			
        String prehashsig = paramNames[0] + "=" + paramVals[0]
                + paramNames[1] + "=" + paramVals[1]
                + paramNames[2] + "=" + paramVals[2]
                + paramNames[4] + "=" + paramVals[4] + secret;
            
        try
        {
            paramVals[3] = Utils.MD5(prehashsig);
            answer = httpPost(url, paramNames, paramVals);
        }
        catch (Exception e)
        {
        }
        
        return answer;
    }

    public String  StreamGet(long since)
    {
        //gets the user wall
        String answer = "";
        String[] paramNames = new String[5];
        String[] paramVals = new String[5];
        paramNames[0] = "api_key";
        paramNames[1] = "method";
        paramNames[2] = "session_key";
        paramNames[3] = "sig";
        paramNames[4] = "starttime";
        paramNames[5] = "v";
        paramVals[0] = api_key;
        paramVals[1] = "Stream.get";
        paramVals[2] = sessionKey;
        paramVals[4] = Long.toString(since);
        paramVals[5] = "1.0";

        String prehashsig = paramNames[0] + "=" + paramVals[0]
                + paramNames[1] + "=" + paramVals[1]
                + paramNames[2] + "=" + paramVals[2]
                + paramNames[4] + "=" + paramVals[4]
                + paramNames[5] + "=" + paramVals[5] + secret;

        try
        {
            paramVals[3] = Utils.MD5(prehashsig);
            answer = httpPost(url, paramNames, paramVals);
        }
        catch (Exception e)
        {
        }

        return answer;
    }

    public String  StatusGet(String userId)
    {
        //status updates of the given userId
        String answer = "";
        String[] paramNames = new String[6];
        String[] paramVals = new String[6];
        paramNames[0] = "api_key";
        paramNames[1] = "method";
        paramNames[2] = "session_key";
        paramNames[3] = "sig";
        paramNames[5] = "v";
        paramNames[4] = "uid";
        paramVals[0] = api_key;
        paramVals[1] = "Status.get";
        paramVals[2] = sessionKey;
        paramVals[5] = "1.0";
        paramVals[4] = userId;

        String prehashsig = paramNames[0] + "=" + paramVals[0]
                + paramNames[1] + "=" + paramVals[1]
                + paramNames[2] + "=" + paramVals[2]
                + paramNames[4] + "=" + paramVals[4]
                + paramNames[5] + "=" +paramVals[5] + secret;
                
        try
        {
            paramVals[3] = Utils.MD5(prehashsig);
            answer = httpPost(url, paramNames, paramVals);
        }
        catch (Exception e)
        {
        }
    			
        return answer;
    }

    public static String httpPost(String urlStr, String[] paramName, String[] paramVal)
            throws Exception
    {
        StringBuilder sb = new StringBuilder();
        try
        {
            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            try
            {
                conn.setRequestMethod("POST");
            }
            catch(ProtocolException e)
            {
                e.printStackTrace();
            }

            conn.setDoOutput(true);
            conn.setDoInput(true);
            conn.setUseCaches(false);
            conn.setAllowUserInteraction(false);
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

            // Create the form content
            OutputStream out = conn.getOutputStream();
            Writer writer = new OutputStreamWriter(out, "UTF-8");
            for (int i = 0; i < paramName.length; i++)
            {
                writer.write(paramName[i]);
                writer.write("=");
                writer.write(URLEncoder.encode(paramVal[i], "UTF-8"));
                writer.write("&");
            }
            writer.close();
            out.close();

            if (conn.getResponseCode() != 200)
            {
                throw new IOException(conn.getResponseMessage());
            }

            // Buffer the result into a string
            BufferedReader rd = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            while ((line = rd.readLine()) != null)
            {
                sb.append(line + "\n");
            }
            rd.close();
            conn.disconnect();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        
        return sb.toString();
    }

    public List<Item> getAll() throws Exception
    {
        String stream = StreamGet();
        return parseStream(stream);
    }

    public List<Item> getAll(Date since) throws Exception
    {
        String stream = StreamGet(since.getTime());
        return parseStream(stream);
    }

    public List<Item> parseStream(String stream)
    {
        List<Item> streamList = new Vector<Item>();
        String[] streamArray = stream.split("\n");

        int i=0;
        String temp = "";
        String source = "Facebook";
        Date timestamp = new Date();
        String friendname = "";
        String content = "";
        // Type has been deprecated, and there seem to be hundreds of type ids.
        //   And I can't find any easy way to identify what each id means.
        String type = "Facebook Wall Message";

        while(i < streamArray.length)
        {
            temp = streamArray[i].trim();

            if(temp.startsWith("<stream_post>"))
            {
                timestamp = new Date();
                friendname = "";
                content = "";
            }
            if(temp.startsWith("<source_id>"))
            {
                friendname = temp.substring(11,temp.length()-12);
            }
            if(temp.startsWith("<created_time>"))
            {
                timestamp = new Date(Integer.parseInt(temp.substring(14,temp.length()-15)));
            }
            if(temp.startsWith("<message>"))
            {
                content = temp.substring(9);
                while(!content.endsWith("</message>"))
                {
                    i++;
                    temp = streamArray[i].trim();
                    content = content + "\n" + temp;
                }
                content = content.substring(0, content.length()-10);
            }
            if(temp.startsWith("</stream_post>"))
            {
                Item tempItem = new Item(source,timestamp,friendname,content,type);
                streamList.add(tempItem);
            }
            i++;
        }
        return streamList;
    }

}
