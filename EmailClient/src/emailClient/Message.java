package emailClient;

import java.util.*;
import java.text.SimpleDateFormat;

public class Message
{

    MIME MIMEConformant = new MIME();;
    String sendFrom;
    String sendTo;
    private String msgBody;
    private String msgHeader;
    private String crlf = "\r\n";

    ArrayList<String> filePaths = new ArrayList<String>();

    Message(String to, String from, String subject, String body)
    {
        sendFrom = from;
        sendTo = to;

        msgBody = body.replaceAll("^[.]", "..");
        msgBody = msgBody.replaceAll("\n[.]", "\n..");
//        msgBody = msgBody.replaceAll("\n", crlf); //dont need this one i guess?
        CreateHeader(subject);
    }

    private void CreateHeader(String subject)
    {
        // http://www.docjar.org/docs/api/java/text/SimpleDateFormat.html#rfc822timezone
        Date now = new Date();
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy hh:mm:ss Z (zzz)");
        String date = format.format(now);

        msgHeader = "From: " + sendFrom + crlf;
        msgHeader += "To: " + sendTo + crlf;
        msgHeader += "Subject: " + subject + crlf;
        msgHeader += "Date: " + date + crlf;
    }

    //call this one time after attachments are added
    public String GetFullMessage()
    {
        // Possibly have the GUI create a MIMEData as it goes
        //   and have it passed as a parameter?

        MIMEData mimeData = new MIMEData();

        // A MIMEData must be set with proper variables prior to ComposeMIME()

        // Set contentType ("text","image","audio","video","application","message","multipart")
        // Defaults to text

        // Set contentSubtype -- varies on contentType
        // Defaults to plain,jpeg,basic,mpeg,octet-stream,RFC822,mixed

        // Set contentParamNames and contentParamValues
        // Text/plain defaults to charset = US-ASCII

        // Set contentDispositionType ("inline","attachment")
        // Defaults to attachment

        // Set encodingType ("7bit","8bit","binary","quoted-printable","base64"
        // Defaults to 7bit if contentDispositionType is undefined
        //             quoted-printable if contentDispositionType is inline
        //             base64 if contentDispositionType is attachment

        ArrayList<MIMEData> attachments = new ArrayList();
        if(filePaths.size() > 0)
        {
            mimeData.contentType = "multipart";
            mimeData.contentSubtype = "mixed";
            mimeData.multiPart.add(0);
            attachments.add(new MIMEData());
            attachments.get(0).unencodedData = msgBody;
        }
        else
        {
            mimeData.unencodedData = msgBody;
        }
        for(int i=0; i<filePaths.size(); i++)
        {
            // Set contentType, contentSubtype, contentParamNames, contentParamValues

            // Set encodingType ("7bit","8bit","binary","quoted-printable","base64"
            // Defaults to base64

            // Filename and size will be handled by ComposeMIME
            // Dates are not currently handled, as java seemingly cannot obtain that data

            mimeData.multiPart.add(attachments.size());
            attachments.add(new MIMEData());
            attachments.get(i+1).contentDispositionType = "attachment";
            attachments.get(i+1).filePath = filePaths.get(i);
        }

        msgBody = MIMEConformant.ComposeMIME(mimeData,attachments);
        String finalMsg = msgHeader + msgBody + crlf + "." + crlf;
        System.out.println(finalMsg);
        return finalMsg;
    }

    public void AddAttachment(String filePath)
    {
        filePaths.add(filePath);
    }
}
