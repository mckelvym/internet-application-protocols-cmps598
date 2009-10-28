package twitter_friend_feed;
import org.eclipse.swt.*;
import org.eclipse.swt.events.*;
import org.eclipse.swt.layout.*;
import org.eclipse.swt.widgets.*;
import org.eclipse.ui.part.ViewPart;
import twitter4j.*;

public class View extends ViewPart {
	public static final String ID = "twitter_friend_feed.view";
	Text usernameText;
	Text passwordText;
	Button connectButton;
	Text outputText;
	
	/**
	 * This is a callback that will allow us to create the viewer and initialize
	 * it.
	 */
	public void createPartControl(Composite parent) {
		parent.setLayout(new GridLayout(1, false));
		{
			Group authGroup = new Group(parent, SWT.NONE);
			authGroup.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 1, 1));
			authGroup.setText("Authentication: [Username] [Password]");
			GridLayout layout = new GridLayout(3, false);
			layout.verticalSpacing = 0;
			layout.marginHeight = 0;
			authGroup.setLayout(layout);
			{
				usernameText = new Text(authGroup, SWT.BORDER);
				usernameText.setBackground(SWTResourceManager.getColor(SWT.COLOR_WHITE));
				usernameText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
				usernameText.setText("cmps598");
				
				passwordText = new Text(authGroup, SWT.BORDER | SWT.PASSWORD);
				passwordText.setBackground(SWTResourceManager.getColor(SWT.COLOR_WHITE));
				passwordText.setLayoutData(new GridData(SWT.FILL, SWT.CENTER, true, false, 1, 1));
				passwordText.setText("REDACTED");
				
				connectButton = new Button(authGroup, SWT.NONE);
				connectButton.setText("Connect");
				connectButton.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false, 1, 1));
				connectButton.addSelectionListener(new SelectionAdapter(){
					public void widgetSelected(SelectionEvent e){						
						Twitter twitter = new Twitter(usernameText.getText(), passwordText.getText());
						java.util.List<Status> statuses;
			           	
						outputText.setText("Fetching information..\n");
						outputText.append("\n-FRIENDS----------------------\n");
			            
						try{
							statuses = twitter.getFriendsTimeline();
							for (Status status : statuses) {
								 outputText.append(status.getUser().getName() + "[" + status.getCreatedAt() + "]:" +
				                                   status.getText() + "\n\n");
				            }
				            statuses = twitter.getUserTimeline();
				            outputText.append("\n-YOU--------------------------\n");
				            for (Status status : statuses) {
				            	outputText.append(status.getUser().getName() + ":" +
				                                   status.getText() + "\n");
				            }
//				            twitter.update("TWITTER4J!!");
//				            twitter.createFriendship("shitmydadsays");
//				            Status status = twitter.show(81642112l);
//				            System.out.println("------------------------------");
//				            System.out.println("Showing " + status.getUser().getName() +
//				                               "'s status updated at " + status.getCreatedAt());
//				            System.out.println(status.getText());
						} catch (Exception e1) {
							// TODO Auto-generated catch block
							e1.printStackTrace();
						}
					}
				});
				
				outputText = new Text(authGroup, SWT.BORDER | SWT.MULTI | SWT.V_SCROLL | SWT.WRAP);
				outputText.setBackground(SWTResourceManager.getColor(SWT.COLOR_WHITE));
				outputText.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true, 3, 1));
			}
		}
	}

	/**
	 * Passing the focus request to the viewer's control.
	 */
	public void setFocus() {

	}
}