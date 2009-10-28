package emailClient;

import java.util.ArrayList;

public class MIMEData
{
    public Double MIMEVersion = -1.0;

    public String contentType = new String();
    public String contentSubtype = new String();
    public ArrayList<String> contentParamNames = new ArrayList<String>();
    public ArrayList<String> contentParamValues = new ArrayList<String>();

    public String encodingType = new String();

    public String contentDispositionType = new String();
    public ArrayList<String> contentDispositionParamNames = new ArrayList<String>();
    public ArrayList<String> contentDispositionParamValues = new ArrayList<String>();

    public String encodedData = new String();
    public String unencodedData = new String();

    public String filePath = new String(); //used only for composing MIME

    public ArrayList<Integer> multiPart = new ArrayList<Integer>();
    public String boundary = new String();
}