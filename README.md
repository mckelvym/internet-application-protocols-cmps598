# Internet Application Protocols (CMPS 598) Class Projects

## About

Class projects and files for Internet Application Protocols (CMPS 598) in the Fall of 2009.

## Context

The projects use Java 6 and Eclipse 3.5. The email client of the other group uses NetBeans. In February 2012, the assn 2 and assn 3 sources were reformatted, and `dnsjava_test` was extended. That change has its own commit.

The PDF files of the report and the design draft are later exports made with LibreOffice.

| Folder | Tool | Task |
|---|---|---|
| [assn2_rcat_rcatd](assn2_rcat_rcatd) | Java sockets | Remote `cat`: a client gets a file from a server |
| [assn3_rcatd_advanced](assn3_rcatd_advanced) | Java threads, log4j | The `rcatd` server as a daemon that serves many clients |
| [dnsjava_test](dnsjava_test) | dnsjava | DNS lookup test |
| [EmailServer](EmailServer) | Java sockets, dnsjava | Group assignment 1: SMTP and POP3 server |
| [twitter_friend_feed](twitter_friend_feed) | Eclipse RCP, twitter4j | Desktop application that shows a Twitter friend timeline |
| [social_aggregator](social_aggregator) | Java, ROME, twitter4j, Last.fm and Digg libraries | Class project: collect posts from social sites into one RSS feed |
| [social_aggregator_web_frontend](social_aggregator_web_frontend) | PHP | Web pages for the social aggregator |
| [EmailClient](EmailClient) | NetBeans, Swing | Group assignment 1: the email client of the other group (see [Credits](#credits)) |
| [echo_server](echo_server) | `com.sun.net.httpserver` | HTTP echo server example (see [Credits](#credits)) |

## Build

[build.sh](build.sh) compiles the Java projects into `build/` with a current JDK (tested with JDK 17). It does not compile `twitter_friend_feed`, because that project needs Eclipse RCP. For example:

```
./build.sh
java -cp build/assn2_rcat_rcatd RCatd 1093 &
java -cp build/assn2_rcat_rcatd RCat localhost 1093 assn2_rcat_rcatd/test
```

## [assn2_rcat_rcatd](assn2_rcat_rcatd)

[RCat](assn2_rcat_rcatd/src/RCat.java) is a client and [RCatd](assn2_rcat_rcatd/src/RCatd.java) is a server. The client connects to the server and sends a file name. The server sends `MEOW OK`, then the lines of the file, then `MEOW MEOW`. When the file does not exist, the server sends only `MEOW MEOW`, and the client prints an error. The default port is 1093. [TCPSocket](assn2_rcat_rcatd/src/TCPSocket.java) has the socket helper methods, and [doc/](assn2_rcat_rcatd/doc) has the javadoc. The [README](assn2_rcat_rcatd/README) has the instructions.

To compile and run, with the [rcatd](assn2_rcat_rcatd/rcatd) and [rcat](assn2_rcat_rcatd/rcat) scripts and the [test](assn2_rcat_rcatd/test) file:

```
cd assn2_rcat_rcatd
mkdir bin && (cd src && javac -d ../bin *.java)
./rcatd 1093 &
./rcat localhost 1093 test
```

Output:

```
This
is
a
test
file.
```

When the file does not exist, the client prints `Error: file not found.`.

Known limitations:

- The server serves one client at a time.
- The server sends any file that the client names. It does not limit the files to one folder.

## [assn3_rcatd_advanced](assn3_rcatd_advanced)

This version of `rcatd` runs as a daemon. The [rcatd](assn3_rcatd_advanced/rcatd) script starts the server in the background and writes the process ID to `RCatd.pid`. `./rcatd stop` stops the server. [RCatd](assn3_rcatd_advanced/src/RCatd.java) starts a [TCPFileRequestHandler](assn3_rcatd_advanced/src/TCPFileRequestHandler.java) thread for each client, so it serves many clients at the same time. It waits one second after each line that it sends. [Daemon](assn3_rcatd_advanced/src/Daemon.java) closes the standard output, and [Program](assn3_rcatd_advanced/src/Program.java) stops the server on shutdown. The server writes its messages to the file `log` with log4j ([log4j.properties](assn3_rcatd_advanced/src/log4j.properties)). The [README](assn3_rcatd_advanced/README) has the instructions.

To compile and run, with the [compile](assn3_rcatd_advanced/compile) and [rcat](assn3_rcatd_advanced/rcat) scripts and the [test](assn3_rcatd_advanced/test) file:

```
cd assn3_rcatd_advanced
mkdir bin && ./compile
cp src/log4j.properties bin/
./rcatd 1094
./rcat localhost 1094 test
./rcatd stop
```

The client prints the ten lines of `test`, one line each second. Two clients at the same time both get all ten lines. Part of the `log` file:

```
[DEBUG] 42:22 (Daemon.java:daemonize:27) - Adding shutdown hook.
[INFO ] 42:23 (TCPFileRequestHandler.java:run:51) - Filename requested: 'test'
[DEBUG] 42:33 (TCPFileRequestHandler.java:run:101) - Closing streams and connection.
[INFO ] 42:33 (Program.java:shutdown:15) - Shutdown requested.
```

Known limitations:

- The `compile` script does not copy `src/log4j.properties` to `bin/`, and it fails when `bin/` does not exist. Without the copy step, log4j prints warnings and writes no `log` file.
- The server sends any file that the client names.

## [dnsjava_test](dnsjava_test)

A test of the dnsjava library. The email server uses dnsjava to find MX hosts. The 2009 version of [Main.java](dnsjava_test/src/Main.java) prints the MX records of `gmail.com`. The 2012 version prints the address and the NS records of `gmail.com`, `google.com`, `yahoo.com` and `npr.org`. The 2012 version also has the dnsjava examples in a comment.

Known limitations:

- The 2012 version asks for NS records, so the code that prints MX records does not run.

## [EmailServer](EmailServer)

Group assignment 1. The class made two groups: one group wrote an email server, and the other group wrote an email client. The two groups agreed on the minimum SMTP implementation of RFC 5321 section 4.5.1, and on POP3 from RFC 1939. My parts were the SMTP side of the server and help with the design. My report on the assignment is in [report/](EmailServer/report) ([PDF](EmailServer/report/report.pdf), [ODT](EmailServer/report/report.odt)).

The server in [src/](EmailServer/src) has these parts:

- [TcpManager](EmailServer/src/TcpManager.java), [TcpClientHandler](EmailServer/src/TcpClientHandler.java), [ITcp](EmailServer/src/ITcp.java), [ITcpListener](EmailServer/src/ITcpListener.java), [IEmailProtocol](EmailServer/src/IEmailProtocol.java): the socket layer and the interfaces between the parts (troyji).
- [SMTPHandler](EmailServer/src/SMTPHandler.java), [SmtpCommand](EmailServer/src/SmtpCommand.java), [SmtpResponses](EmailServer/src/SmtpResponses.java), [SMTPRelay](EmailServer/src/SMTPRelay.java), [SMTPClient](EmailServer/src/SMTPClient.java), [SMTPMessage](EmailServer/src/SMTPMessage.java): the SMTP protocol and the relay to other servers.
- [POP3Handler](EmailServer/src/POP3Handler.java), [POP3Command](EmailServer/src/POP3Command.java), [POP3Responses](EmailServer/src/POP3Responses.java), [MailPair](EmailServer/src/MailPair.java): the POP3 protocol (dallas).
- [EmailDatabase](EmailServer/src/EmailDatabase.java), [IEmailDatabase](EmailServer/src/IEmailDatabase.java): the mail storage.
- [Main](EmailServer/src/Main.java), [Daemon](EmailServer/src/Daemon.java): start the server as a daemon.

The SMTP server listens on port 8080, and the POP3 server listens on port 8081. Each user has a folder with the same name in the working folder, and each mail is a file in it. The server accepts mail for users that have a folder. The local domain is the host name of the computer. The server sends other mail to the MX host of `cacs.louisiana.edu`. When it cannot send a mail, it saves the mail to a `.msgq` file and tries again later. [javadoc/](EmailServer/javadoc) has the javadoc from October 2009.

To compile and run, with the [compile](EmailServer/compile) and [emailserver](EmailServer/emailserver) scripts:

```
cd EmailServer
mkdir bin && ./compile
cp src/log4j.properties bin/
mkdir alice
./emailserver
```

An SMTP session with `nc localhost 8080` (the host name is replaced with `myhost`):

```
220 myhost Hello world. Ready for action; Thu, 24 Dec 2026 20:40:46 -0500
HELO client.example
250 myhost Hello there.
MAIL FROM:<bob@example.com>
250 Ok.
RCPT TO:<alice@myhost>
250 Ok.
DATA
354 Enter mail with '.' on line by itself.
Subject: Test

Hello Alice.
.
250 Ok.
QUIT
221 Closing connection.
```

A POP3 session with `nc localhost 8081` (the address is replaced with `192.0.2.1`):

```
+OK POP3 server ready
USER alice
+OK user go ahead
PASS x
+OK password valid
STAT
+OK 1 115
LIST
+OK 1 (115 octets)
1 115
.
RETR 1
+OK 1798162847872
Received: by 192.0.2.1 with SMTP id 1798162847872; Thu, 24 Dec 2026 20:40:47 -0500
Subject: Test

Hello Alice.

.
QUIT
+OK quit successfull
```

The server writes its messages to `email.log`. `./emailserver stop` stops the server.

Known limitations:

- The POP3 server accepts any password for a user that exists.
- The relay sends all mail for other domains to the MX host of `cacs.louisiana.edu`. The code that finds the MX host of the recipient domain is in a comment.
- The javadoc is older than the code. It shows classes that are not in `src/` (`Email`, `EmailHeader`, `EmailHeaderComparator`, `ITcpObserver`, `TcpSocket`).

## [twitter_friend_feed](twitter_friend_feed)

An Eclipse RCP application with one [view](twitter_friend_feed/src/twitter_friend_feed/View.java). You type a Twitter user name and password, then click Connect. The view shows the friend timeline and the user timeline of the account. It uses twitter4j 2.0.9.

To run it, import the folder into Eclipse with the Plug-in Development Environment, then run it as an Eclipse application.

Known limitations:

- It uses the Twitter API with a user name and password. Twitter turned off that kind of sign-in in 2010, so the application cannot connect today.
- Errors go only to the console as stack traces.

## [social_aggregator](social_aggregator)

A class project. A POOP ("Peer Of Our Peer") file lists the accounts of a user on social sites, and the names of the friends. [stephen.poop](social_aggregator/stephen.poop) is a sample. A wrapper class for each site gets the posts of the user and the friends as [Item](social_aggregator/src/Item.java) objects. [RssBuilder](social_aggregator/src/RssBuilder.java) writes the items to one RSS feed. The design draft gives the part of each person ([PDF](social_aggregator/docs/SocialAggregatorDesignDraft1.pdf), [RTF](social_aggregator/docs/SocialAggregatorDesignDraft1.rtf)).

The classes in [src/](social_aggregator/src):

- [ISourceWrapper](social_aggregator/src/ISourceWrapper.java), [Item](social_aggregator/src/Item.java), [Identity](social_aggregator/src/Identity.java), [POOP](social_aggregator/src/POOP.java), [Utils](social_aggregator/src/Utils.java), [RSSWrapper](social_aggregator/src/RSSWrapper.java): the wrapper interface, the data classes, and the RSS wrapper.
- [TwitterWrapper](social_aggregator/src/TwitterWrapper.java), [DiggWrapper](social_aggregator/src/DiggWrapper.java), [LastFMWrapper](social_aggregator/src/LastFMWrapper.java), [LiveJournalWrapper](social_aggregator/src/LiveJournalWrapper.java), [FacebookWrapper](social_aggregator/src/FacebookWrapper.java): the wrappers for the other sites.
- [RssBuilder](social_aggregator/src/RssBuilder.java) (troyji), [RSSEngine](social_aggregator/src/RSSEngine.java) and [RSSPoopHandler](social_aggregator/src/RSSPoopHandler.java) (Noble Willis): the RSS output and the engine that reads the POOP files and [active.users](social_aggregator/active.users).
- [Main](social_aggregator/src/Main.java): gets the items from each site with the class test accounts and writes [test.rss](social_aggregator/test.rss). [test.html](social_aggregator/test.html) links to the feed.

[httpclient/](social_aggregator/httpclient) is a copy of the Apache Commons HttpClient source. The Digg library uses it.

The [web front end](social_aggregator_web_frontend) has the PHP pages. [login.php](social_aggregator_web_frontend/login.php) asks for a name. [infopage.php](social_aggregator_web_frontend/infopage.php) asks for the Twitter, Digg and LiveJournal accounts, and gets a Facebook session through [facebookname.php](social_aggregator_web_frontend/facebookname.php). It adds the accounts to the POOP file of the user. In the design draft, the web pages are the part of Morgan and Stephen.

Known limitations:

- The wrappers need API keys and account passwords to connect.
- The web pages write the passwords as plain text to the POOP files.

## Credits

- [EmailClient](EmailClient): the email client of the other group (Morgan, Stephen and Luke). It reads its settings from [config.txt](EmailClient/config.txt) in the working folder. To run it: `cd EmailClient && java -jar dist/emailClient.jar`.
- [EmailServer](EmailServer): written with troyji and dallas, as shown by the `@author` tags.
- [social_aggregator](social_aggregator): the whole class wrote it. The design draft names Bharath, Luke, Dallas, Mark, Morgan, Stephen, Troy, Noble and Arun. The `@author` tags name troyji and Noble Willis.
- [EchoServer.java](echo_server/src/EchoServer.java): by Andrew Cowie, from the `com.sun.net.httpserver` example in the OpenJDK, under the GPL version 2. It listens on `http://localhost:8000/echo` and sends back each request in an HTML page.
- [SWTResourceManager.java](twitter_friend_feed/src/twitter_friend_feed/SWTResourceManager.java): by Instantiations, Inc.
- Libraries:
  - log4j 1.2.15
  - dnsjava 2.0.7
  - JavaMail (`mailapi.jar`) and JavaBeans Activation Framework (`activation.jar`)
  - twitter4j 2.0.9 and 2.0.10
  - ROME 1.0 and JDOM
  - the Digg API library 1.3.7
  - last.fm-bindings by Janni Kovacs
  - Apache Commons HttpClient (in [social_aggregator/httpclient/](social_aggregator/httpclient))
  - the Swing Application Framework, Beans Binding, swing-layout and SwingWorker jars from NetBeans ([EmailClient/dist/lib/](EmailClient/dist/lib))
  - `algorithm.jar` (`com.sinotar.algorithm`: Base64, quoted-printable and SHA)
