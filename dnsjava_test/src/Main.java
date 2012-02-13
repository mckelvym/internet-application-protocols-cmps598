import java.net.UnknownHostException;

import org.xbill.DNS.Address;
import org.xbill.DNS.Lookup;
import org.xbill.DNS.MXRecord;
import org.xbill.DNS.NSRecord;
import org.xbill.DNS.Record;
import org.xbill.DNS.TextParseException;
import org.xbill.DNS.Type;

public class Main
{

	/**
	 * dnsjava examples
	 * 
	 * All of these examples are code fragments. Code using these fragments
	 * should check exceptions when appropriate, and should: import
	 * org.xbill.DNS.*; Get the IP address associated with a name:
	 * 
	 * 
	 * InetAddress addr = Address.getByName("www.dnsjava.org");
	 * 
	 * Get the MX target and preference of a name:
	 * 
	 * 
	 * Record [] records = new Lookup("gmail.com", Type.MX).run(); for (int i =
	 * 0; i < records.length; i++) { MXRecord mx = (MXRecord) records[i];
	 * System.out.println("Host " + mx.getTarget() + " has preference ",
	 * mx.getPriority()); }
	 * 
	 * Query a remote name server for its version:
	 * 
	 * 
	 * Lookup l = new Lookup("version.bind.", Type.TXT, DClass.CH);
	 * l.setResolver(new SimpleResolver(args[0])); l.run(); if (l.getResult() ==
	 * Lookup.SUCCESSFUL) System.out.println(l.getAnswers()[0].rdataToString());
	 * 
	 * Transfer a zone from a server and print it:
	 * 
	 * 
	 * ZoneTransferIn xfr = ZoneTransferIn.newAXFR(new Name("."), "192.5.5.241",
	 * null); List records = xfr.run(); for (Iterator it = records.iterator();
	 * it.hasNext(); ) System.out.println(it.next());
	 * 
	 * Use DNS dynamic update to set the address of a host to a value specified
	 * on the command line:
	 * 
	 * 
	 * Name zone = Name.fromString("dyn.test.example."); Name host =
	 * Name.fromString("host", zone); Update update = new Update(zone);
	 * update.replace(host, Type.A, 3600, args[0]);
	 * 
	 * Resolver res = new SimpleResolver("10.0.0.1"); res.setTSIGKey(new
	 * TSIG(host, base64.fromString("1234"))); res.setTCP(true);
	 * 
	 * Message response = res.send(update);
	 * 
	 * Manipulate domain names:
	 * 
	 * 
	 * Name n = Name.fromString("www.dnsjava.org"); Name o =
	 * Name.fromString("dnsjava.org"); System.out.println(n.subdomain(o)); //
	 * True
	 * 
	 * System.out.println(n.compareTo(o)); // > 0
	 * 
	 * Name rel = n.relativize(o); // the relative name 'www' Name n2 =
	 * Name.concatenate(rel, o); System.out.println(n2.equals(n)); // True
	 * 
	 * // www // dnsjava // org for (int i = 0; i < n.labels(); i++)
	 * System.out.println(n.getLabelString(i));
	 */
	public static void main(final String[] args) throws TextParseException,
			UnknownHostException
	{
		final String[] servers = new String[] { "gmail.com", "google.com",
				"yahoo.com", "npr.org" };
		for (final String serverName : servers)
		{
			System.out.println(serverName + " -> "
					+ Address.getByName(serverName).getHostAddress());

			final Record[] records = new Lookup(serverName, Type.NS).run();
			for (final Record record : records)
			{
				if (record instanceof MXRecord)
				{
					final MXRecord mx = (MXRecord) record;
					System.out.println("\tMXRecord {host=" + mx.getTarget()
							+ ", preference=" + mx.getPriority() + "}");
				}
				else if (record instanceof NSRecord)
				{
					final NSRecord ns = (NSRecord) record;
					System.out.println("\t{name=" + ns.getName() + ", target="
							+ ns.getTarget() + "}");
				}
				else
				{
					System.out.println("\t" + record.getName() + " "
							+ record.getClass());
				}
			}
		}
	}

}
