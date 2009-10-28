package emailClient;

import java.io.*;
import com.sinotar.algorithm.*;

public class Encoding
{
    public String DecodeString(String type, String data)
    {
        String decodedData = null;
        if(type.equals("quoted-printable"))
        {
            decodedData = DecodeQuotedPrintable(data);
        }
        else if(type.equals("base64"))
        {
            decodedData = DecodeBase64(data);
        }
        else
        {
            decodedData = data;
        }
        return decodedData;
    }

    public String EncodeString(String type, String data)
    {
        String encodedData = null;
        if(type.equals("quoted-printable"))
        {
            encodedData = EncodeQuotedPrintable(data);
        }
        else if(type.equals("base64"))
        {
            byte[] bytes = type.getBytes();
            encodedData = EncodeBase64(bytes);
        }
        else
        {
            encodedData = data;
        }
        return encodedData;
    }

    public String EncodeFile(String type, File file)
    {
        String encodedData = null;
        if(type.equals("quoted-printable"))
        {
            try
            {
                String string = GetStringFromFile(file);
                encodedData = EncodeQuotedPrintable(string);
            }
            catch (IOException ex)
            {
                //oops
            }
        }
        else if(type.equals("base64"))
        {
            try
            {
                byte[] bytes = GetBytesFromFile(file);
                encodedData = EncodeBase64(bytes);
            }
            catch (IOException ex)
            {
                //oops
            }
        }
        else
        {
            try
            {
                String string = GetStringFromFile(file);
                encodedData = string;
            }
            catch (IOException ex)
            {
                //oops
            }
        }
        return encodedData;
    }

    private String GetStringFromFile(File file) throws IOException
    {
        InputStream is = new FileInputStream(file);
        InputStreamReader isr = new InputStreamReader(is);
        BufferedReader input = new BufferedReader(isr);
        String string = null;
        String inputString = input.readLine();
        while(inputString != null)
        {
            string = string + inputString;
            inputString = input.readLine();
        }
        input.close();
        isr.close();
        is.close();
        return string;
    }

    private byte[] GetBytesFromFile(File file) throws IOException
    {
        InputStream is = new FileInputStream(file);
        long length = file.length();
        if (length > Integer.MAX_VALUE)
        {
            // File is too large
        }
        byte[] bytes = new byte[(int) length];
        is.read(bytes);

        is.close();
        return bytes;
   }

    private String EncodeQuotedPrintable(String data)
    {
        return QuotedPrintable.encode(data);
    }

    private String EncodeBase64(byte[] data)
    {
        return Base64.encode(data);
        //sun.misc.BASE64Encoder encoder = new sun.misc.BASE64Encoder();
        //return encoder.encodeBuffer(data);
    }

    private String DecodeQuotedPrintable(String data)
    {
        String string = null;
        try
        {
            string = QuotedPrintable.decode(data);
        }
        catch (AlgorithmException ex)
        {
            //oops
        }
        return string;
    }

    private String DecodeBase64(String data)
    {
        String string = null;
        byte bytes[];
        try
        {
            bytes = Base64.decode(data);
            string = new String(bytes);
        }
        catch (AlgorithmException ex)
        {
            //oops
        }
        return string;
    }
}