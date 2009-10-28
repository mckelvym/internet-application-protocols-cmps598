/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package emailClient;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.regex.*;

/**
 *
 * @author Morgan
 */
//This is just enough info for the list of emails to show stuff
public class MailFile {

   String filepath = "";
   String header = "";
   String from = "";
   String to = "";
   String date = "";
   String subject = "";

   MailFile(String path) {
      Pattern fromPattern = Pattern.compile("from[:]\\s*", Pattern.CASE_INSENSITIVE);
      Pattern toPattern = Pattern.compile("to[:]\\s*", Pattern.CASE_INSENSITIVE);
      Pattern subjPattern = Pattern.compile("subject[:]\\s*", Pattern.CASE_INSENSITIVE);
      Pattern datePattern = Pattern.compile("date[:]\\s*", Pattern.CASE_INSENSITIVE);
      filepath = path;
      File mailfile = new File(path);

      try {
         BufferedReader input = new BufferedReader(new FileReader(mailfile));
         String line = ""; //not declared within while loop
        /*
          * readLine is a bit quirky :
          * it returns the content of a line MINUS the newline.
          * it returns null only for the END of the stream.
          * it returns an empty String if two newlines appear in a row.
          */
         while (!(line = input.readLine()).equals("")) {
            header += line + "\r\n";
            Matcher m = fromPattern.matcher(line);
            if (line.toLowerCase().startsWith("from:")) {
               from = fromPattern.matcher(line).replaceAll("");
            } else if (line.toLowerCase().startsWith("to:")) {
               to = toPattern.matcher(line).replaceAll("");
            } else if (line.toLowerCase().startsWith("subject:")) {
               subject = subjPattern.matcher(line).replaceAll("");
            } else if (line.toLowerCase().startsWith("date:")) {
               date = datePattern.matcher(line).replaceAll("");
            }
         }
      } catch (Exception e) {
      }
   }
   public String getBody(){
       String body="";
       try {
         BufferedReader input = new BufferedReader(new FileReader(filepath));
         String line = "";
         //read and ignore header
         while (!(input.readLine()).equals("")) {
         }
         while ((line = input.readLine()) != null) {
            body += line + "\r\n";
         }
      } catch (Exception e) {
      }
       return body;
   }
}

//http://appjavadev.blogspot.com/2007/12/javalangstring-replaceall-case.html
