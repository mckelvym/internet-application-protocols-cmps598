import java.util.Date;

/**
 * 
 */

/**
 * @author mark
 *
 */
public class Item {
	
	private String source;
	private Date timestamp;
	private String friendname;
	private String content;
	private String type;
	/**
	 * 
	 */
	public Item() {
		// TODO Auto-generated constructor stub
	}
	
	public Item(String source, Date timestamp, String friendname, String content, String type){
		this.source = source;
		this.timestamp = timestamp;
		this.friendname = friendname;
		this.content = content;
		this.type = type;
	}
	
	/**
	 * @return the source
	 */
	public String getSource() {
		return source;
	}
	/**
	 * @param source the source to set
	 */
	public void setSource(String source) {
		this.source = source;
	}
	/**
	 * @return the timestamp
	 */
	public Date getTimestamp() {
		return timestamp;
	}
	/**
	 * @param timestamp the timestamp to set
	 */
	public void setTimestamp(Date timestamp) {
		this.timestamp = timestamp;
	}
	/**
	 * @return the friendname
	 */
	public String getFriendname() {
		return friendname;
	}
	/**
	 * @param friendname the friendname to set
	 */
	public void setFriendname(String friendname) {
		this.friendname = friendname;
	}
	/**
	 * @return the content
	 */
	public String getContent() {
		return content;
	}
	/**
	 * @param content the content to set
	 */
	public void setContent(String content) {
		this.content = content;
	}
	/**
	 * @return the type
	 */
	public String getType() {
		return type;
	}
	/**
	 * @param type the type to set
	 */
	public void setType(String type) {
		this.type = type;
	}
	
	
}
