import java.io.File;
import java.io.FilenameFilter;

public class SMTPMessageQueue implements FilenameFilter{

	public SMTPMessageQueue() throws Exception {
		String files[] = new File(".").list(this);
		for (int i = 0; i < files.length; i++){
			SMTPMessage msg = SMTPMessage.open(files[i]);
			new SMTPRelay(SmtpResponses.getMX(msg.getForwardDomain()), 25, msg).start();
		}
	}

	public boolean accept(File arg0, String arg1) {
		if (arg1.endsWith(".msgq"))
			return true;
		else return false;
	}
}
