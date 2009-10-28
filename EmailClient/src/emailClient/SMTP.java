package emailClient;

import java.io.*;

public class SMTP {

    Message msg;
    Connection conn;

    SMTP(String hostname, int port, Message message) {
        conn = new Connection(hostname, port);
        msg = message;
    }

    public String SendMessage() {
        String reply = "Mail Sent";

        try {
            conn.Connect();
            CheckResponse();
            conn.Write("HELO test");
            CheckResponse();
            conn.Write("mail from:" + msg.sendFrom);
            CheckResponse();
            //TODO: be able to handle multiple recipients. At least split on commas
            conn.Write("rcpt to:" + msg.sendTo);
            CheckResponse();
            conn.Write("DATA");
            CheckResponse();
            conn.Write(msg.GetFullMessage());
            CheckResponse();
            conn.Write("QUIT");
            conn.Disconnect();

        } catch (Exception e) {
            reply = "ERROR:" + e.getMessage();
        }
        return reply;
    }

    private void CheckResponse() throws Exception {
        String response = "";
        boolean failure = false;

        try {
            response = conn.Read();
            String replyNum = response.substring(0, 1);

            switch (Integer.parseInt(replyNum)) {
                //should probably break down some of these and give better answers
                //to the user. eg: "invalid address" or something?
                case 2:                  //good response
                case 3:
                    break;           //good response
                default:
                    failure = true; //not good response
            }
        } catch (IOException e) {
            throw new Exception("Server gave unexpected reply.");
        }

        if (failure) {
            //log bad response
            throw new Exception(response.substring(4, response.length()));
        } else {
            ;//log good response
        }
    }
}


//javadocs: http://java.sun.com/javase/downloads/index_jdk5.jsp
