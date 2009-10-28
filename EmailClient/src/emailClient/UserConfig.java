/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package emailClient;

/**
 *
 * @author sthomas
 */
public class UserConfig {

   private String smtp;
   private String smtpport;
   private String pop;
   private String popport;
   private String user;
   private String pass;
   private String from;
   private String mailbox;

   public UserConfig() {
      smtp = "";
      pop = "";
      user = "";
      pass = "";
      from = "";
      smtpport = "25";
      popport = "110";
      mailbox = "";
   }

   public String getsmtp() {
      return smtp;
   }

   public String getpop() {
      return pop;
   }

   public String getpopport() {
      return popport;
   }

   public String getsmtpport() {
      return smtpport;
   }

   public String getuser() {
      return user;
   }

   public String getpass() {
      return pass;
   }

   public String getfrom() {
      return from;
   }

   public String getmailbox() {
      return mailbox;
   }

   public void setsmtp(String me) {
      smtp = me;
   }

   public void setpop(String me) {
      pop = me;
   }

   public void setsmtpport(String me) {
      smtpport = me;
   }

   public void setpopport(String me) {
      popport = me;
   }

   public void setuser(String me) {
      user = me;
   }

   public void setpass(String me) {
      pass = me;
   }

   public void setfrom(String me) {
      from = me;
   }

   public void setmailbox(String me) {      
      mailbox = me;
   }
}

