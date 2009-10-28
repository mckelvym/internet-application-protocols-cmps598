package emailClient;

import java.io.*;
import java.util.*;

public class MIME
{
    private String crlf = "\r\n";
    static String boundaryChars = "0123456789abcdefghijklmnopqrstuvwxyz" +
            "ABCDEFGHIJKLMNOPQRSTUVWXYZ'()+_,-./:=?";

    private String AddMimeVersionHeader(String message)
    {
        message = "MIME-Version: 1.0" + crlf + message;
        return message;
    }

    private String AddContentTypeHeader(String type, String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        String header;
        header = "Content-Type: " + type;
        if(!subtype.equals(""))
        {
            header = header + "/" + subtype;
        }
        for(int i=0; i<parameterNames.size(); i++)
        {
            header = header + "; " + parameterNames.get(i) + " = \"" + parameterValues.get(i) + "\"";
        }
        header = header + crlf;
        return header;
    }

    private String AddTextHeader()
    {
        ArrayList<String> parameterNames = new ArrayList<String>();
        ArrayList<String> parameterValues = new ArrayList<String>();
        parameterNames.add("charset");
        parameterValues.add("US-ASCII");
        return AddTextHeader("plain",parameterNames,parameterValues);
    }
    
    private String AddText(String data)
    {
        ArrayList<String> parameterNames = new ArrayList<String>();
        ArrayList<String> parameterValues = new ArrayList<String>();
        parameterNames.add("charset");
        parameterValues.add("US-ASCII");
        return AddText("plain",parameterNames,parameterValues,data);
    }
    
    private String AddTextHeader(String subtype)
    {
        return AddTextHeader(subtype,new ArrayList<String>(),new ArrayList<String>());
    }
    
    private String AddText(String subtype, String data)
    {
        return AddText(subtype,new ArrayList<String>(),new ArrayList<String>(),data);
    }

    private String AddPlainTextHeader(String charset)
    {
        ArrayList<String> parameterNames = new ArrayList<String>();
        ArrayList<String> parameterValues = new ArrayList<String>();
        parameterNames.add("charset");
        parameterValues.add(charset);
        return AddTextHeader("plain",parameterNames,parameterValues);
    }

    private String AddPlainText(String charset, String data)
    {
        ArrayList<String> parameterNames = new ArrayList<String>();
        ArrayList<String> parameterValues = new ArrayList<String>();
        parameterNames.add("charset");
        parameterValues.add(charset);
        return AddText("plain",parameterNames,parameterValues,data);
    }

    private String AddTextHeader(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("text",subtype,parameterNames,parameterValues);
    }

    private String AddText(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        String textHeader = AddTextHeader(subtype,parameterNames,parameterValues);
        String text = textHeader + data;
        return text;
    }

    private String AddImageHeader()
    {
        return AddImageHeader("jpeg",new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddImage(String data)
    {
        return AddImage("jpeg",new ArrayList<String>(),new ArrayList<String>(),data);
    }

    private String AddImageHeader(String subtype,ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("image",subtype,parameterNames,parameterValues);
    }

    private String AddImage(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        String imageHeader = AddImageHeader(subtype,parameterNames,parameterValues);
        String image = imageHeader + crlf + data;
        return image;
    }

    private String AddAudioHeader()
    {
        return AddAudioHeader("basic",new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddAudio(String data)
    {
        return AddAudio("basic",new ArrayList<String>(),new ArrayList<String>(),data);
    }

    private String AddAudioHeader(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("audio",subtype,parameterNames,parameterValues);
    }

    private String AddAudio(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        String audioHeader = AddAudioHeader(subtype,parameterNames,parameterValues);
        String audio = audioHeader + crlf + data;
        return audio;
    }

    private String AddVideoHeader()
    {
        return AddVideoHeader("mpeg",new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddVideo (String data)
    {
        return AddVideo("mpeg",new ArrayList<String>(),new ArrayList<String>(),data);
    }

    private String AddVideoHeader(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("video",subtype,parameterNames,parameterValues);
    }

    private String AddVideo(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        String videoHeader = AddVideoHeader(subtype,parameterNames,parameterValues);
        String video = videoHeader + crlf + data;
        return video;
    }

    private String AddApplicationHeader()
    {
        return AddApplicationHeader("octet-stream",new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddApplication(String data)
    {
        return AddApplication("octet-stream",new ArrayList<String>(),new ArrayList<String>(),data);
    }

    private String AddApplicationHeader(ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddApplicationHeader("Octet-Stream",parameterNames,parameterValues);
    }

    private String AddApplication(ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        return AddApplication("octet-otream",parameterNames,parameterValues,data);
    }

    private String AddApplicationHeader(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("application",subtype,parameterNames,parameterValues);
    }

    private String AddApplication(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        String applicationHeader = AddApplicationHeader(subtype,parameterNames,parameterValues);
        String application = applicationHeader + crlf + data;
        return application;
    }

    private String AddMessageHeader()
    {
        return AddMessageHeader("RFC822",new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddMessage(String data)
    {
        return AddMessage("RFC822",new ArrayList<String>(),new ArrayList<String>(),data);
    }
    
    private String AddMessageHeader(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("message",subtype,parameterNames,parameterValues);
    }

    private String AddMessage(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, String data)
    {
        String messageHeader = AddMessageHeader(subtype,parameterNames,parameterValues);
        String message = messageHeader + crlf + data;
        return message;
    }
    
    private String RandomizeBoundary()
    {
        String boundary = new String();
        int maxNum = boundaryChars.length();
        Random generator = new Random();
        int num;
        for(int i=0; i<30; i++)
        {
            num = generator.nextInt(maxNum);
            boundary = boundary + boundaryChars.charAt(num);
        }
        return boundary;
    }

    private String AddMultipart(ArrayList<String> data)
    {
        return AddMultipart("mixed",new ArrayList<String>(),new ArrayList<String>(),data);
    }
    
    private String AddMultipartHeader(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues)
    {
        return AddContentTypeHeader("multipart",subtype,parameterNames,parameterValues);
    }

    private String AddMultipart(String subtype, ArrayList<String> parameterNames, ArrayList<String> parameterValues, ArrayList<String> data)
    {
        parameterNames.add("boundary");
        String boundary = RandomizeBoundary();
        parameterValues.add(boundary);
        String multipart = new String();
        multipart = multipart + crlf + "--" + boundary;
        for(int i=0; i<data.size(); i++)
        {
            if(!data.get(i).equals(""))
            {
                multipart = multipart + crlf + data.get(i) + crlf + "--" + boundary;
            }
        }
        multipart = multipart + "--" + crlf;
        return multipart;
    }

    private String AddDispositionHeader()
    {
        return AddDispositionHeader("attachment",new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddDispositionHeader(String dispositionType, ArrayList<String> dispositionParameterNames, ArrayList<String> dispositionParameterValues)
    {
        String dispositionHeader = "Content-Disposition: " + dispositionType;
        for(int i=0; i<dispositionParameterNames.size(); i++)
        {
            dispositionHeader = dispositionHeader + "; " + dispositionParameterNames.get(i) + " = \"" + dispositionParameterValues.get(i) + "\"";
        }
        return dispositionHeader;
    }

    private String AddData(String input)
    {
        return AddData("attachment",input,new ArrayList<String>(),new ArrayList<String>());
    }

    private String AddData(String dispositionType, String input, ArrayList<String> fileParameterNames, ArrayList<String> fileParameterValues)
    {
        String dispositionHeader = AddDispositionHeader(dispositionType,fileParameterNames,fileParameterValues);
        String data = dispositionHeader + crlf + input;
        return data;
    }

    private String AddDataFromFile(String dispositionType, String filePath, String encodingType)
    {
        File file = new File(filePath);
        ArrayList<String> fileParameterNames = new ArrayList<String>();
        ArrayList<String> fileParameterValues = new ArrayList<String>();
        fileParameterNames.add("filename");
        fileParameterValues.add(file.getName());
        fileParameterNames.add("size");
        fileParameterValues.add(Long.toString(file.length()));
        String data = EncodeFile(encodingType,file);
        data = crlf + data;
        data = AddEncoding(encodingType,data);
        data = AddData(dispositionType,data,fileParameterNames,fileParameterValues);
        return data;
    }

    // 7bit, 8bit, binary, quoted-printable, base64
    private String AddEncodingHeader(String encodingType)
    {
        String encodingHeader;
        encodingHeader = "Content-Transfer-Encoding: " + encodingType + crlf;
        return encodingHeader;
    }

    private String AddEncoding(String encodingType, String data)
    {
        String encodingHeader = AddEncodingHeader(encodingType);
        String encoding = encodingHeader + data;
        return encoding;
    }

    private String EncodeFile(String encodingType, File file)
    {
        Encoding encoder = new Encoding();
        String encodedData = encoder.EncodeFile(encodingType, file);
        return encodedData;
    }

    private String EncodeString(String encodingType, String data)
    {
        Encoding encoder = new Encoding();
        String encodedData = encoder.EncodeString(encodingType, data);
        return encodedData;
    }

    private String DecodeString(String encodingType, String data)
    {
        Encoding decoder = new Encoding();
        String decodedData = decoder.DecodeString(encodingType, data);
        return decodedData;
    }

    private String RemoveWhiteSpace(String line)
    {
        String result = new String();
        for(int i=0; i<line.length(); i++)
        {
            if(line.substring(i, i+1).equals(" "))
            {
                //System.out.println("Space removed");
            }
            else if(line.substring(i, i+1).equals("\t"))
            {
                //System.out.println("Tab removed");
            }
            else if(line.substring(i, i+1).equals("\n"))
            {
                //System.out.println("Endline removed");
            }
            else
            {
                result = result + line.substring(i, i+1);
            }
        }
        return result;
    }

    private String QuotedRemoveWhiteSpace(String line)
    {
        String newLine = new String();
        String lineSplit[] = line.split("\"");
        for(int i=0; i<lineSplit.length; i+=2)
        {
            lineSplit[i] = RemoveWhiteSpace(lineSplit[i]);
        }
        for(int i=0; i<lineSplit.length; i++)
        {
            newLine = newLine + lineSplit[i] + "\"";
        }
        return newLine;
    }

    private String RemoveComments(String line)
    {
        String input = line;
        String result = new String();
        int commentFlag = 0;
        int quoteFlag = 0;
        int checkFlag;
        for(int i=0; i<input.length(); i++)
        {
            checkFlag = 0;
            if(commentFlag == 0 && quoteFlag == 0)
            {
                if(input.substring(i, i+1).equals("("))
                {
                    commentFlag = 1;
                }
                if(input.substring(i, i+1).equals("\""))
                {
                    quoteFlag = 1;
                    checkFlag = 1;
                }
            }
            if(commentFlag == 0)
            {
                result = result + input.substring(i, i+1);
            }
            if(commentFlag == 1)
            {
                if(input.substring(i, i+1).equals(")"))
                {
                    commentFlag = 0;
                }
            }
            if(quoteFlag == 1 && checkFlag == 0)
            {
                if(input.substring(i,i+1).equals("\""))
                {
                    quoteFlag = 0;
                }
            }
        }
        return result;
    }

    private String RemoveQuotedStrings(String line)
    {
        String result = new String();
        int quoteFlag = 0;
        int checkFlag;
        for(int i=0; i<line.length(); i++)
        {
            checkFlag = 0;
            if(quoteFlag == 0 && line.substring(i, i+1).equals("\""))
            {
                quoteFlag = 1;
                checkFlag = 1;
            }
            if(quoteFlag == 0)
            {
                result = result + line.substring(i, i+1);
            }
            if(quoteFlag == 1 && checkFlag == 0 &&
                    line.substring(i, i+1).equals("\""))
            {
                quoteFlag = 0;
            }
        }
        return result;
    }

    private double DetermineMimeVersion(String mimeVersionHeader)
    {
        mimeVersionHeader = RemoveComments(mimeVersionHeader);
        mimeVersionHeader = RemoveWhiteSpace(mimeVersionHeader);
        mimeVersionHeader = mimeVersionHeader.toLowerCase();
        if(mimeVersionHeader.startsWith("mime-version:"))
        {
            mimeVersionHeader = mimeVersionHeader.substring(13);
            double version = Double.parseDouble(mimeVersionHeader);
            return version;
        }
        return -1;
    }

    private String DetermineContentType(String contentTypeHeader)
    {
        contentTypeHeader = RemoveComments(contentTypeHeader);
        contentTypeHeader = RemoveWhiteSpace(contentTypeHeader);
        contentTypeHeader = contentTypeHeader.toLowerCase();
        if (contentTypeHeader.startsWith("content-type:"))
        {
            contentTypeHeader = contentTypeHeader.substring(13);
            String type[] = contentTypeHeader.split("/");
            type[0] = type[0].toLowerCase();
            return type[0];
        }
        return new String();
    }

    private String DetermineContentSubtype(String contentTypeHeader, String type)
    {
        contentTypeHeader = RemoveComments(contentTypeHeader);
        contentTypeHeader = RemoveWhiteSpace(contentTypeHeader);
        contentTypeHeader = contentTypeHeader.toLowerCase();
        if (contentTypeHeader.startsWith("content-type:"))
        {
            contentTypeHeader = contentTypeHeader.toLowerCase();
            contentTypeHeader = contentTypeHeader.substring(13);
            String subtype[];
            if(type.equals("text"))
            {
                contentTypeHeader = contentTypeHeader.substring(4);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "plain";
                }
                return subtype[0].substring(1);
            }
            else if(type.equals("image"))
            {
                contentTypeHeader = contentTypeHeader.substring(5);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "jpeg";
                }
                return subtype[0].substring(1);
            }
            else if(type.equals("audio"))
            {
                contentTypeHeader = contentTypeHeader.substring(5);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "basic";
                }
                return subtype[0].substring(1);
            }
            else if(type.equals("video"))
            {
                contentTypeHeader = contentTypeHeader.substring(5);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "mpeg";
                }
                return subtype[0].substring(1);
            }
            else if(type.equals("application"))
            {
                contentTypeHeader = contentTypeHeader.substring(11);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "octet-stream";
                }
                return subtype[0].substring(1);
            }
            else if(type.equals("message"))
            {
                contentTypeHeader = contentTypeHeader.substring(7);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "rfc822".substring(1);
                }
                return subtype[0].substring(1);
            }
            else if(type.equals("multipart"))
            {
                contentTypeHeader = contentTypeHeader.substring(8);
                subtype = contentTypeHeader.split(";");
                if(subtype[0].equals(""))
                {
                    return "mixed".substring(1);
                }
                return subtype[0];
            }
            else
            {
                return new String();
            }
        }
        return new String();
    }

    // Assumes type = text
    private String DetermineCharset(String contentTypeHeader)
    {
        contentTypeHeader = RemoveComments(contentTypeHeader);
        contentTypeHeader = QuotedRemoveWhiteSpace(contentTypeHeader);
        contentTypeHeader = contentTypeHeader.toLowerCase();
        if (contentTypeHeader.startsWith("content-type:"))
        {
            contentTypeHeader = contentTypeHeader.substring(13);
            contentTypeHeader = contentTypeHeader.toLowerCase();
            if(contentTypeHeader.startsWith("text/"))
            {
                contentTypeHeader = contentTypeHeader.substring(5);
                String textCharset[] = contentTypeHeader.split(";");
                int flag = 0;
                String charset = new String();
                for(int i=1;i<textCharset.length;i++)
                {
                    if(textCharset[i].startsWith("charset="))
                    {
                        if(flag == 0)
                        {
                            flag = 1;
                            charset = textCharset[i].substring(8);
                            if(charset.startsWith("\""))
                            {
                                String charset2;
                                int j=i+1;
                                while(!charset.endsWith("\""))
                                {
                                    if(j<textCharset.length)
                                    {
                                        charset2 = textCharset[j];
                                        charset = charset + ";" + charset2;
                                        j++;
                                    }
                                    else
                                    {
                                        return "us-ascii";
                                    }
                                }
                                charset = charset.substring(1, charset.length()-1);
                                i = j;
                            }
                        }
                        else
                        {
                            charset = "us-ascii";
                            flag = 1;
                        }
                    }
                }
                return charset;
            }
            return new String();
        }
        return new String();
    }
    
    private int DetermineParameterNum(String contentTypeHeader, String header)
    {
        contentTypeHeader = RemoveComments(contentTypeHeader);
        contentTypeHeader = RemoveWhiteSpace(contentTypeHeader);
        contentTypeHeader = contentTypeHeader.toLowerCase();
        if (contentTypeHeader.startsWith(header))
        {
            contentTypeHeader = contentTypeHeader.substring(header.length());
            contentTypeHeader = contentTypeHeader.toLowerCase();
            contentTypeHeader = RemoveQuotedStrings(contentTypeHeader);
            String split[] = contentTypeHeader.split(";");
            return split.length-1;
        }
        return 0;
    }

    private ArrayList<String> DetermineParameterNames(String contentTypeHeader, String header)
    {
        ArrayList<String> contentParameterNames = new ArrayList<String>();
        contentTypeHeader = RemoveComments(contentTypeHeader);
        contentTypeHeader = RemoveWhiteSpace(contentTypeHeader);
        contentTypeHeader = contentTypeHeader.toLowerCase();
        if (contentTypeHeader.startsWith(header))
        {
            contentTypeHeader = contentTypeHeader.substring(header.length());
            contentTypeHeader = contentTypeHeader.toLowerCase();
            contentTypeHeader = RemoveQuotedStrings(contentTypeHeader);
            String split[] = contentTypeHeader.split(";");
            String parameterName[];
            for(int i=1; i<split.length; i++)
            {
                parameterName = split[i].split("=");
                contentParameterNames.add(parameterName[0]);
            }
            return contentParameterNames;
        }
        return new ArrayList<String>();
    }

    private ArrayList<String> DetermineParameterValues(String contentTypeHeader, String header)
    {
        ArrayList<String> contentParameterValues = new ArrayList<String>();
        contentTypeHeader = RemoveComments(contentTypeHeader);
        contentTypeHeader = QuotedRemoveWhiteSpace(contentTypeHeader);
        String contentTypeHeader2 = contentTypeHeader.toLowerCase();
        if (contentTypeHeader2.startsWith(header))
        {
            contentTypeHeader = contentTypeHeader.substring(header.length());
            int valueFlag = 0;
            int quoteFlag = 0;
            int valueCheckFlag = 0;
            int quoteCheckFlag = 0;
            String value = new String();
            for(int i=0; i<contentTypeHeader.length(); i++)
            {
                if(valueFlag == 1 && quoteFlag == 0 &&
                        contentTypeHeader.substring(i,i+1).equals(";"))
                {
                    contentParameterValues.add(value);
                    value = new String();
                    valueFlag = 0;
                    quoteCheckFlag = 0;
                }
                if(valueFlag == 1 && quoteFlag == 0 && valueCheckFlag == 0 &&
                        contentTypeHeader.substring(i,i+1).equals("\""))
                {
                    return new ArrayList<String>();
                }
                if(valueFlag == 1 && quoteFlag == 0 && quoteCheckFlag == 1 &&
                        !contentTypeHeader.substring(i,i+1).equals(";"))
                {
                    return new ArrayList<String>();
                }
                if(quoteFlag == 1 &&
                        contentTypeHeader.substring(i,i+1).equals("\""))
                {
                    quoteFlag = 0;
                }
                if(valueFlag == 1 && valueCheckFlag == 1 &&
                        contentTypeHeader.substring(i,i+1).equals("\""))
                {
                    quoteFlag = 1;
                    quoteCheckFlag = 1;
                }
                if(valueFlag == 1 &&
                        !contentTypeHeader.substring(i,i+1).equals("\""))
                {
                    value = value + contentTypeHeader.substring(i,i+1);
                }
                valueCheckFlag = 0;
                if(valueFlag == 0 &&
                        contentTypeHeader.substring(i, i+1).equals("="))
                {
                    valueFlag = 1;
                    valueCheckFlag = 1;
                }
            }
            if(quoteFlag == 0 && quoteCheckFlag == 1 && valueFlag == 1)
            {
                contentParameterValues.add(value);
            }
            return contentParameterValues;
        }
        return new ArrayList<String>();
    }

    private String DetermineContentTransferEncodingMechanism(String contentTransferEncodingHeader)
    {
        contentTransferEncodingHeader = RemoveWhiteSpace(contentTransferEncodingHeader);
        contentTransferEncodingHeader = RemoveComments(contentTransferEncodingHeader);
        contentTransferEncodingHeader = contentTransferEncodingHeader.toLowerCase();
        if(contentTransferEncodingHeader.startsWith("content-transfer-encoding:"))
        {
            contentTransferEncodingHeader = contentTransferEncodingHeader.substring(26);
            contentTransferEncodingHeader = contentTransferEncodingHeader.toLowerCase();
            return contentTransferEncodingHeader;
        }
        return new String();
    }

    private String DetermineContentDispositionType(String contentDispositionHeader)
    {
        contentDispositionHeader = RemoveWhiteSpace(contentDispositionHeader);
        contentDispositionHeader = RemoveComments(contentDispositionHeader);
        contentDispositionHeader = contentDispositionHeader.toLowerCase();
        if(contentDispositionHeader.startsWith("content-disposition:"))
        {
            contentDispositionHeader = contentDispositionHeader.substring(20);
            contentDispositionHeader = contentDispositionHeader.toLowerCase();
            String split[];
            split = contentDispositionHeader.split(";");
            if(split[0].equals("inline"))
            {
                return "inline";
            }
            else if(split[0].equals("attachment"))
            {
                return "attachment";
            }
            else
            {
                return new String();
            }
        }
        return new String();
    }

    public MIMEData ParseMIME(String input)
    {
        MIMEData mime = new MIMEData();

        //System.out.println(input);

        String data[];
        data = input.split(crlf);

        int i = 0;
        int versionFlag = 0;
        double mimeVersion = -1;
        while(!data[i].equals("") && i<data.length)
        {
            mimeVersion = DetermineMimeVersion(data[i]);
            if(mimeVersion != -1)
            {
                if(versionFlag == 0)
                {
                    mime.MIMEVersion = mimeVersion;
                    versionFlag = 1;
                }
                else
                {
                    if(mimeVersion != mime.MIMEVersion)
                    {
                        mime.MIMEVersion = -1.0;
                    }
                }
            }
            i++;
        }

        if(mime.MIMEVersion == 1)
        {
            i = 0;
            int typeFlag = 0;
            int paramFlag = -1;
            String contentType = new String();
            while(!data[i].equals("") && i<data.length)
            {
                contentType = DetermineContentType(data[i]);
                contentType = contentType.toLowerCase();
                if(!contentType.equals(""))
                {
                    if(typeFlag == 0)
                    {
                        if(contentType.equals("text") ||
                                contentType.equals("image") ||
                                contentType.equals("audio") ||
                                contentType.equals("video") ||
                                contentType.equals("application") ||
                                contentType.equals("multipart") ||
                                contentType.equals("message"))
                        {
                            mime.contentType = contentType;
                            mime.contentSubtype = DetermineContentSubtype(data[i], contentType);
                            paramFlag = i;
                        }
                        else
                        {
                            mime.contentType ="application";
                            mime.contentSubtype = "octet-stream";
                            mime.contentParamNames = new ArrayList<String>();
                            mime.contentParamValues = new ArrayList<String>();
                            paramFlag = -1;
                        }
                        typeFlag = 1;
                    }
                    else
                    {
                        mime.contentType = "application";
                        mime.contentSubtype = "octet-stream";
                        mime.contentParamNames = new ArrayList<String>();
                        mime.contentParamValues = new ArrayList<String>();
                        paramFlag = -1;
                    }
                }
                i++;
            }
            if(typeFlag == 0)
            {
                mime.contentType = "text";
                mime.contentSubtype = "plain";
                mime.contentParamNames.add("charset");
                mime.contentParamValues.add("us-ascii");
                paramFlag = -1;
            }
            if(paramFlag > -1)
            {
                mime.contentParamNames = DetermineParameterNames(data[paramFlag], "content-type:");
                mime.contentParamValues = DetermineParameterValues(data[paramFlag], "content-type:");
            }
        }

        if(mime.MIMEVersion == 1)
        {
            i=0;
            int encodingFlag = 0;
            String encodingType = new String();
            while(!data[i].equals("") && i<data.length)
            {
                encodingType = DetermineContentTransferEncodingMechanism(data[i]);
                encodingType = encodingType.toLowerCase();
                if(!encodingType.equals(""))
                {
                    if(encodingFlag == 0)
                    {
                        if(encodingType.equals("7bit") ||
                                encodingType.equals("8bit") ||
                                encodingType.equals("binary") ||
                                encodingType.equals("quoted-printable") ||
                                encodingType.equals("base64"))
                        {
                            mime.encodingType = encodingType;
                        }
                        else
                        {
                            mime.contentType = "application";
                            mime.contentSubtype = "octet-stream";
                            mime.contentParamNames = new ArrayList<String>();
                            mime.contentParamValues = new ArrayList<String>();
                            mime.encodingType = "7bit";
                        }
                        encodingFlag = 1;
                    }
                    else
                    {
                        mime.contentType = "application";
                        mime.contentSubtype = "octet-stream";
                        mime.contentParamNames = new ArrayList<String>();
                        mime.contentParamValues = new ArrayList<String>();
                        mime.encodingType = "7bit";
                    }
                }
                i++;
            }
            if(encodingFlag == 0)
            {
                mime.encodingType = "7bit";
            }
        }

        if(mime.MIMEVersion == 1)
        {
            i=0;
            int contentDispositionFlag = 0;
            int paramFlag = -1;
            String contentDispositionType = new String();
            while(!data[i].equals("") && i<data.length)
            {
                contentDispositionType = DetermineContentDispositionType(data[i]);
                contentDispositionType = contentDispositionType.toLowerCase();
                if(!contentDispositionType.equals(""))
                {
                    if(contentDispositionFlag == 0)
                    {
                        if(contentDispositionType.equals("inline") ||
                                contentDispositionType.equals("attachment"))
                        {
                            mime.contentDispositionType = contentDispositionType;
                            paramFlag = i;
                        }
                        else
                        {
                            mime.contentDispositionType = "attachment";
                            paramFlag = -1;
                        }
                        contentDispositionFlag = 1;
                    }
                    else
                    {
                        mime.contentDispositionType = "attachment";
                        paramFlag = -1;
                    }
                }
                i++;
            }
            if(contentDispositionFlag == 0)
            {
                if(mime.contentType.equals("application"))
                {
                    mime.contentDispositionType = "attachment";
                }
                else
                {
                    mime.contentDispositionType = "inline";
                }
                paramFlag = -1;
            }
            if(paramFlag > -1)
            {
                mime.contentDispositionParamNames = DetermineParameterNames(data[paramFlag], "content-disposition:");
                mime.contentDispositionParamValues = DetermineParameterValues(data[paramFlag], "content-disposition:");
            }
        }

        if(mime.MIMEVersion == 1)
        {
            i=0;
            String encodedData = new String();
            while(!data[i].equals("") && i<data.length)
            {
                i++;
            }

            if(data[i].equals("") && i<data.length)
            {
                for(int j=i+1; j<data.length; j++)
                {
                    encodedData = encodedData + data[j] + crlf;
                }
            }
            mime.encodedData = encodedData;

            String decodedData = new String();
            if(mime.contentDispositionType.equals("inline"))
            {
                if(!mime.encodingType.equals(""))
                {
                    decodedData = DecodeString(mime.encodingType,encodedData);
                    mime.unencodedData = decodedData;
                }
                else
                {
                    mime.unencodedData = encodedData;
                }
            }
            else if(mime.contentDispositionType.equals("attachment"))
            {
            }
            else
            {
                decodedData = DecodeString(mime.encodingType,encodedData);
                mime.unencodedData = decodedData;
            }
        }

        if(mime.MIMEVersion == 1)
        {
            if(mime.contentType.equals("multipart"))
            {
                String boundary = new String();
                ArrayList<MIMEData> multiPart = new ArrayList<MIMEData>();
                for(int j=0; j<mime.contentParamNames.size(); j++)
                {
                    if(mime.contentParamNames.get(j).toLowerCase().equals("boundary"))
                    {
                        boundary = mime.contentParamValues.get(j);
                    }
                }
                if(!boundary.equals(""))
                {
                    boundary = "--" + boundary;
                    String split[] = mime.unencodedData.split(crlf);
                    String current = new String();
                    int boundaryStart = 0;
                    for(int j=0; j<split.length; j++)
                    {
                        if(split[j].startsWith(boundary) && boundaryStart == 1)
                        {
                            //System.out.println(current);
                            current = "Mime-Version: 1.0" + crlf + current;
                            multiPart.add(ParseMIME(current));
                            current = new String();
                        }
                        if(split[j].startsWith(boundary) && boundaryStart == 0)
                        {
                            boundaryStart = 1;
                        }
                        if (!split[j].startsWith(boundary) && boundaryStart == 1)
                        {
                            current = current + split[j] + crlf;
                        }
                    }
                }
                mime.unencodedData = new String();
                for(int j=0; j<multiPart.size(); j++)
                {
                    if(!multiPart.get(j).unencodedData.equals(""))
                    {
                        mime.unencodedData = mime.unencodedData + multiPart.get(j).unencodedData + crlf;
                    }
                }
                System.out.println(mime.unencodedData);
            }
        }

        return mime;
    }

    public MIMEFile SaveAttachment(MIMEData input)
    {
        MIMEFile file = new MIMEFile();
        for(int i=0; i<input.contentDispositionParamNames.size(); i++)
        {
            if(input.contentDispositionParamNames.get(i).equals("filename"))
            {
                file.filename = input.contentDispositionParamValues.get(i);
            }
            if(input.contentDispositionParamNames.get(i).equals("creation-date"))
            {
                file.creationDate = input.contentDispositionParamValues.get(i);
            }
            if(input.contentDispositionParamNames.get(i).equals("modification-date"))
            {
                file.modificationDate = input.contentDispositionParamValues.get(i);
            }
            if(input.contentDispositionParamNames.get(i).equals("read-date"))
            {
                file.readDate = input.contentDispositionParamValues.get(i);
            }
            if(input.contentDispositionParamNames.get(i).equals("size"))
            {
                file.size = input.contentDispositionParamValues.get(i);
            }
        }

        String decodedData = new String();
        if(!input.encodingType.equals(""))
        {
            decodedData = DecodeString(input.encodingType,input.encodedData);
            file.data = decodedData.split(crlf);
        }

        return file;
    }

    public String ComposeMIME(MIMEData input, ArrayList<MIMEData> attachments)
    {
        String output = new String();

        String encodedData = new String();
        
        ArrayList<String> mp = new ArrayList<String>();

        if(input.contentType.equals("multipart"))
        {
            for(int m=0; m<input.multiPart.size(); m++)
            {
                mp.add(ComposeMIME(attachments.get(input.multiPart.get(m)),attachments));
            }
            input.unencodedData = AddMultipart(input.contentSubtype,input.contentParamNames,input.contentParamValues,mp);
            encodedData = EncodeString("quoted-printable",input.unencodedData);
            encodedData = crlf + encodedData;
            output = AddEncoding("quoted-printable",encodedData);
            output = AddMultipartHeader(input.contentSubtype, input.contentParamNames,input.contentParamValues) + output;
        }
        else
        {
            if(!input.contentDispositionType.equals(""))
            {
                if(input.contentDispositionType.equals("inline"))
                {
                    if(!input.encodingType.equals(""))
                    {
                        if(input.encodingType.equals("7bit") ||
                                input.encodingType.equals("8bit") ||
                                input.encodingType.equals("binary") ||
                                input.encodingType.equals("quoted-printable") ||
                                input.encodingType.equals("base64"))
                        {
                            encodedData = EncodeString(input.encodingType,input.unencodedData);
                            encodedData = crlf + encodedData;
                            output = AddEncoding(input.encodingType,encodedData);
                        }
                        else
                        {
                            encodedData = EncodeString("quoted-printable",input.unencodedData);
                            encodedData = crlf + encodedData;
                            output = AddEncoding("quoted-printable",encodedData);
                        }
                    }
                    else
                    {
                        encodedData = EncodeString("quoted-printable",input.unencodedData);
                        encodedData = crlf + encodedData;
                        output = AddEncoding("quoted-printable",encodedData);
                    }
                    AddData("inline",output,input.contentDispositionParamNames,input.contentDispositionParamValues);
                }
                else if(input.contentDispositionType.equals("attachment"))
                {
                    if(!input.encodingType.equals(""))
                    {
                        if(input.encodingType.equals("7bit") ||
                                input.encodingType.equals("8bit") ||
                                input.encodingType.equals("binary") ||
                                input.encodingType.equals("quoted-printable") ||
                                input.encodingType.equals("base64"))
                        {
                            encodedData = AddDataFromFile("attachment",input.filePath,input.encodingType);
                        }
                        else
                        {
                            encodedData = AddDataFromFile("attachment",input.filePath,"base64");
                        }
                    }
                    else
                    {
                        encodedData = AddDataFromFile("attachment",input.filePath,"base64");
                    }
                    output = encodedData;
                }
                else
                {
                    if(!input.encodingType.equals(""))
                    {
                        if(input.encodingType.equals("7bit") ||
                                input.encodingType.equals("8bit") ||
                                input.encodingType.equals("binary") ||
                                input.encodingType.equals("quoted-printable") ||
                                input.encodingType.equals("base64"))
                        {
                            encodedData = EncodeString(input.encodingType,input.unencodedData);
                            encodedData = crlf + encodedData;
                            output = AddEncoding(input.encodingType,encodedData);
                        }
                        else
                        {
                            encodedData = EncodeString("quoted-printable",input.unencodedData);
                            encodedData = crlf + encodedData;
                            output = AddEncoding("quoted-printable",encodedData);
                        }
                    }
                    else
                    {
                        encodedData = EncodeString("quoted-printable",input.unencodedData);
                        encodedData = crlf + encodedData;
                        output = AddEncoding("quoted-printable",encodedData);
                    }
                }
            }
            else
            {
                if(!input.encodingType.equals(""))
                {
                    if(input.encodingType.equals("7bit") ||
                            input.encodingType.equals("8bit") ||
                            input.encodingType.equals("binary") ||
                            input.encodingType.equals("quoted-printable") ||
                            input.encodingType.equals("base64"))
                    {
                        encodedData = EncodeString(input.encodingType,input.unencodedData);
                        encodedData = crlf + encodedData;
                        output = AddEncoding(input.encodingType,encodedData);
                    }
                    else
                    {
                        encodedData = EncodeString("quoted-printable",input.unencodedData);
                        encodedData = crlf + encodedData;
                        output = AddEncoding("quoted-printable",encodedData);
                    }
                }
                else
                {
                    encodedData = EncodeString("quoted-printable",input.unencodedData);
                    encodedData = crlf + encodedData;
                    output = AddEncoding("quoted-printable",encodedData);
                }
            }

            if(!input.contentType.equals(""))
            {
                if(input.contentType.equals("text"))
                {
                    output = AddText(input.contentSubtype,input.contentParamNames,input.contentParamValues,output);
                }
                else if(input.contentType.equals("image"))
                {
                    output = AddImage(input.contentSubtype,input.contentParamNames,input.contentParamValues,output);
                }
                else if(input.contentType.equals("audio"))
                {
                    output = AddAudio(input.contentSubtype,input.contentParamNames,input.contentParamValues,output);
                }
                else if(input.contentType.equals("video"))
                {
                    output = AddVideo(input.contentSubtype,input.contentParamNames,input.contentParamValues,output);
                }
                else if(input.contentType.equals("application"))
                {
                    output = AddApplication(input.contentSubtype,input.contentParamNames,input.contentParamValues,output);
                }
                else if(input.contentType.equals("message"))
                {
                    output = AddMessage(input.contentSubtype,input.contentParamNames,input.contentParamValues,output);
                }
                else if(input.contentType.equals("multipart"))
                {
                    //oops
                }
                else
                {
                    output = AddText(output);
                }
            }
            else
            {
                output = AddText(output);
            }
        }

        output = AddMimeVersionHeader(output);

        return output;
    }
}