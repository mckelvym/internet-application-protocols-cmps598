/**
 * Structure for an SMTP command received from the client as command type and (maybe) arguments.
 * @author mark
 */
public class SmtpCommand {
	/**
	 * Commands supported/recognized.
	 * @author mark
	 *
	 */
	public enum Type {ERROR, EHLO, HELO, MAIL, RCPT, DATA, RSET, NOOP, QUIT, VRFY, EXPN, HELP};
	/**
	 * The class of the command.
	 */
	protected Type commandType;
	/**
	 * The arguments to the command, if available.
	 */
	protected String args;
	/**
	 * The arguments, tokenized by space.
	 */
	protected String[] tokens = null;
	
	@SuppressWarnings("unused")
	private SmtpCommand(){}
	
	/**
	 * Construct a new command with the specified type and arguments string.
	 * @param type Type of command.
	 * @param args Arguments to the command.
	 */
	SmtpCommand(Type type, String args){
		this.commandType = type;
		this.args = args;
	}
	
	/**
	 * Parse the string for known commands, ignores case.
	 * @param command The string containing a single command.
	 * @return The type of command recognized.
	 */
	public static Type getCommandType(String command){
		command = command.toLowerCase();
		if (command.contains("ehlo"))
			return Type.EHLO;
		else if (command.contains("helo"))
			return Type.HELO;
		else if (command.contains("mail"))
			return Type.MAIL;
		else if (command.contains("rcpt"))
			return Type.RCPT;
		else if (command.contains("data"))
			return Type.DATA;
		else if (command.contains("rset"))
			return Type.RSET;
		else if (command.contains("noop"))
			return Type.NOOP;
		else if (command.contains("quit"))
			return Type.QUIT;
		else if (command.contains("vrfy"))
			return Type.VRFY;
		else if (command.contains("expn"))
			return Type.EXPN;
		else if (command.contains("help"))
			return Type.HELP;
		else
			return Type.ERROR;
	}
	
	/**
	 * Get the string representation of a command type.
	 * @param commandType The command type to convert.
	 * @return String representation of commandType.
	 */
	public static String getCommandTypeAsString(Type commandType){
		return commandType.toString();
	}
	
	/**
	 * Parse input string by spaces. Determines command type and if applicable, arguments.
	 * @param input An input string with a command and possible arguments.
	 * @return An SmtpCommand structure.
	 */
	public static SmtpCommand parseCommand(String input){
		int space = input.indexOf(' ');
		if (space > 0){
			String tokens[] = input.split(" ");
			return new SmtpCommand(SmtpCommand.getCommandType(tokens[0]), input.substring(space+1));
		}
		return new SmtpCommand(SmtpCommand.getCommandType(input), "");
	}
	
	/**
	 * @return True if the command type is not ERROR.
	 */
	public boolean valid(){
		return this.commandType != Type.ERROR;
	}
	
	/**
	 * @return True if the length of the string of arguments is nonzero.
	 */
	public boolean hasArguments(){
		return this.args.length() > 0;
	}

	/**
	 * @return the commandType
	 */
	public Type getCommandType() {
		return commandType;
	}

	/**
	 * @return the args
	 */
	public String getArguments() {
		return args;
	}
	
	/**
	 * Get the specified tokenized argument.
	 * @param index An index between 0 and numberOfArguments.
	 * @return Empty string if invalid index or the token at the specified index.
	 */
	public String getArgument(int index){
		if (index >= 0 && index < this.numberOfArguments()){
			return this.tokens[index];
		}
		else return "";
	}
	
	/**
	 * @return The number of arguments based on tokenization by the space character.
	 */
	public int numberOfArguments(){
		if (this.tokens == null)
			tokens = this.args.split(" ");
		return tokens.length;
	}
}
