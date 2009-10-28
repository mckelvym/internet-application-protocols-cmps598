package emailClient;

import java.util.*;
import java.io.*;

public class POP {

    Connection conn;
    String user, pass;
    String crlf = "\r\n";
    String mailBoxLoc = "";
    ArrayList<Integer> msgSizes = new ArrayList<Integer>(); //is msg size useful? idk
    ArrayList<Long> msgIDs = new ArrayList<Long>();

    POP(String hostname, int port, String username, String password, String mailBoxLocation) throws Exception {
        conn = new Connection(hostname, port);
        user = username;
        pass = password;
        mailBoxLoc = mailBoxLocation;

        try {
            new File(mailBoxLoc).mkdirs(); //TODO: check for false and errors if dir wasnt made
        } catch (Exception e) {
            throw new Exception("Could not create directory: " + mailBoxLoc);
        }

        if (!new File(mailBoxLoc).exists()) {
            throw new Exception("Could not create directory: " + mailBoxLoc);
        }

    }

    public String GetMail() {
        int mailCount = 0;
        String reply = "ERROR: Connection failed";
        String line = "";
        String mailName = "";

        try {
            conn.Connect();
            //authentication
            CheckResponse();
            conn.Write("user " + user);
            CheckResponse();
            conn.Write("pass " + pass);
            CheckResponse();

            //Transaction state
            mailCount = Stat();
            List();
            reply = Integer.toString(mailCount) + " messages successfully retrieved";

            //GET MAILS
            for (int i = 0; i < mailCount; i++) {
                Calendar cal = Calendar.getInstance();
                conn.Write("retr " + msgIDs.get(i));

                //if mail is OK to get
                line = CheckResponse();
                mailName = "mail" + Integer.toString(cal.get(cal.YEAR))
                        + Integer.toString(cal.get(cal.MONTH))
                        + Integer.toString(cal.get(cal.DAY_OF_MONTH))
                        + Integer.toString(cal.get(cal.HOUR_OF_DAY))
                        + Integer.toString(cal.get(cal.MINUTE))
                        + Integer.toString(cal.get(cal.SECOND));
                mailName += "M" + Integer.toString(i) + "S" + line.split(" ")[1] + ".txt";

                //create file for mail
                try {
                    FileWriter fstream = new FileWriter(mailBoxLoc + mailName);
                    BufferedWriter out = new BufferedWriter(fstream);
                    while (!(".".equals(line = conn.Read()))) {
                        if (line.length() > 1 && line.substring(0, 1).equals(".")) //remove . stuffing
                        {
                            line = line.substring(1, line.length());
                        }
                        out.write(line + crlf);
                    }
                    out.close();

                    //successfully got that mail? delete it from pop server
                    Dele(msgIDs.get(i));

                } catch (Exception e) {//Catch exception if any
                    reply = "File writing error: " + e.getMessage();
                    break;
                    //System.err.println("File writing error: " + e.getMessage());
                }
            }

            //quit
            conn.Write("QUIT");


            conn.Disconnect();
        } catch (Exception e) {
            reply = "ERROR: " + e.getMessage();
        }
        return reply;
    }

    private void Dele(Long msgId) throws Exception {
        try {
            String line = "";
            conn.Write("DELE " + Long.toString(msgId));
            line = CheckResponse();
        } catch (IOException e) {
            System.out.println("Error writing to socket.");
        }
    }
    private int Stat() throws Exception {
        int count = 0;
        try {
            String line = "";
            conn.Write("stat");
            line = CheckResponse();
            count = Integer.parseInt(line.split(" ")[1]);
        } catch (IOException e) {
            System.out.println("Error writing to socket.");
        }
        return count;
    }

    //will we use this?
    private void List() throws Exception {
        try {
            String line = "";
            conn.Write("list");
            line = CheckResponse();
            while (!(".".equals(line = conn.Read()))) {
                System.out.println(line);
                msgIDs.add(Long.parseLong(line.split(" ")[0]));
                msgSizes.add(Integer.parseInt(line.split(" ")[1]));
            }
        } catch (IOException e) {
            System.out.println("Error writing to socket.");
        }
    }

    private String CheckResponse() throws Exception {
        String response = "";
        boolean failure = false;

        try {
            response = conn.Read();
            String reply = response.substring(0, 3);

            if (!reply.equals("+OK")) {
                failure = true; //not good response
            }
        } catch (Exception e) {
            throw new Exception("Server gave unexpected reply.");
        }

        if (failure) {
            //log bad response
            throw new Exception(response.substring(4, response.length()));
        } else {
            return response;
        }
    }
}
